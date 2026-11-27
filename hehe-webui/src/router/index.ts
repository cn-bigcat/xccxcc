import { IObject } from "@/types/interface";
import { useAppStore } from "@/store";
import { getToken } from "@/utils/cache";
import { getBaseRouteToMeta, registerToRouter } from "@/utils/router";
import NProgress from "nprogress";
import "nprogress/nprogress.css";
import {
  createRouter,
  createWebHashHistory,
  NavigationGuardNext,
  RouteLocationNormalized,
  RouteRecordRaw
} from "vue-router";
import baseRoutes from "./base";
import emits from "@/utils/emits";
import { EMitt } from "@/constants/enum";

/** 动态注册路由时的跳转参数 */
interface DynamicRouteParams {
  path: string;
  query?: IObject;
  meta?: IObject;
}

NProgress.configure({ showSpinner: false });

const router = createRouter({
  history: createWebHashHistory(), //createWebHashHistory() hash模式
  routes: baseRoutes
});

// 路由加载前
router.beforeEach((to, from, next) => {
  //外链：非弹窗打开时中止本路由
  if (to.meta.isNewPage) {
    if (to.query.pop !== "true") {
      next(undefined);
      return false;
    }
  }

  NProgress.start();
  const store = useAppStore();

  if (to.path === "/login") {
    store.$patch({ appIsReady: true, appIsRender: true });
    next();
    return;
  }

  if (store.routes.length) {
    // app 已初始化，走常规导航
    handleInitedNavigation(to, next);
  } else if (getToken()) {
    // 有 token 但未初始化（登录后首次进入/刷新）：初始化后重进
    initAppAndEnter(to, next);
  } else {
    // 未登录
    handleNoTokenNavigation(to, next);
  }
});

// 路由加载后
router.afterEach(() => {
  NProgress.done();
});

/**
 * app 已初始化时的常规导航：同步 tab 与就绪标记后放行；
 * error 页会尝试按重定向来源实时注册组件
 */
const handleInitedNavigation = (to: RouteLocationNormalized, next: NavigationGuardNext) => {
  const store = useAppStore();
  if (to.name === "error") {
    const isMatched = autoRegisterDynamicToRouterAndNext(to);
    if (!isMatched) {
      store.$patch({ appIsRender: true, appIsReady: true });
      next();
    }
    return;
  }
  if (!to.query.pop) {
    const routeMeta: IObject = store.routeToMeta[to.path];
    emits.emit(EMitt.OnPushMenuToTabs, {
      label: to.query._mt || routeMeta.title || to.path,
      value: to.fullPath,
      meta: routeMeta
    });
  }
  store.$patch({ appIsRender: true, appIsReady: true });
  next();
};

/**
 * 登录后首次进入或刷新：拉取菜单/权限/用户/字典并注册动态路由，
 * 再以 replace 重新进入目标页（下一轮守卫走常规导航）
 */
const initAppAndEnter = async (to: RouteLocationNormalized, next: NavigationGuardNext) => {
  const store = useAppStore();
  const dynamicRoutes = await store.initApp();
  const mergeRoute = baseRoutes.concat(dynamicRoutes);
  router.options.routes = mergeRoute;
  registerToRouter(router, mergeRoute);
  if (!to.matched.length) {
    registerDynamicToRouterAndNext({ path: to.path, query: to.query });
  }
  // 直接赋值：$patch 的 DeepPartial 与 RouteRecordRaw 的联合类型不兼容
  store.routes = mergeRoute;
  store.$patch({
    appIsReady: true,
    routeToMeta: { ...store.routeToMeta, ...getBaseRouteToMeta(baseRoutes) }
  });
  // appIsRender 由 replace 重进后的下一轮守卫置 true，无需额外延时
  next({ ...to, replace: true });
};

/**
 * 未登录：仅"新窗口打开的内页"（pop=true）可放行（未匹配路由时实时注册），其余一律回登录页
 */
const handleNoTokenNavigation = (to: RouteLocationNormalized, next: NavigationGuardNext) => {
  const store = useAppStore();
  if (to.query.pop !== "true") {
    next("/login");
    return;
  }
  if (!to.matched.length) {
    registerDynamicToRouterAndNext({ path: to.path, query: to.query });
    store.$patch({ appIsRender: true, appIsReady: true });
    next(to.fullPath);
    return;
  }
  store.$patch({ appIsRender: true, appIsReady: true });
  if (to.meta.requiresAuth) {
    next("/login");
  } else {
    next();
  }
};

/**
 * 获取系统视图路径映射
 * @returns
 */
export const getSysRouteMap = (): IObject => {
  return import.meta.glob([
    "/src/views/**/*.vue",
    "!/src/views/login.vue",
    "!/src/views/error.vue",
    "!/src/views/iframe.vue"
  ]);
};

/**
 * 根据路由path转换为系统视图组件路径
 * @param path
 * @returns
 */
export const toSysViewComponentPath = (path: string): string => {
  path = path.replace("_", "-");
  return `/src/views${path}.vue`;
};
/**
 * 自动注册路由
 * @param to
 * @returns
 */
const autoRegisterDynamicToRouterAndNext = (to: RouteLocationNormalized): boolean => {
  if (to.redirectedFrom) {
    const path = to.redirectedFrom.path;
    const component = matchedSysRouteComponent(path);
    if (component) {
      registerToRouter(router, [
        {
          path: path,
          name: path,
          component,
          redirect: ""
        }
      ]);
      router.push(to.redirectedFrom);
      return true;
    }
  }
  return false;
};

/**
 * 寻找视图组件
 * @param path
 * @returns
 */
const matchedSysRouteComponent = (path: string): any => {
  const sysRouteMap = getSysRouteMap();
  const component = sysRouteMap[toSysViewComponentPath(path)];
  if (!component) {
    console.error("实时注册动态路由失败，未找到组件路径", path);
  }
  return component;
};

/**
 * 实时注册动态路由并直接跳转过去
 * @param route
 */
export const registerDynamicToRouterAndNext = (route: DynamicRouteParams): void => {
  const component = matchedSysRouteComponent(route.path);
  const newRoute: RouteRecordRaw = {
    path: route.path,
    name: route.path,
    component,
    redirect: !component ? { path: "/error", query: { to: 404 }, replace: true } : ""
  };
  registerToRouter(router, [newRoute]);
  router.push(route);
};

export default router;
