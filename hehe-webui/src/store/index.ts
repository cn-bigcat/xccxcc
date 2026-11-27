import { CacheToken } from "@/constants/cacheKey";
import { getSysRouteMap } from "@/router";
import baseService from "@/service/baseService";
import { removeCache } from "@/utils/cache";
import { mergeServerRoute } from "@/utils/router";
import { defineStore } from "pinia";
import type { RouteRecordRaw } from "vue-router";
import type { IObject } from "@/types/interface";

/** 当前登录用户信息 */
export interface UserInfo {
  id: string;
  username: string;
  realName: string;
  email: string;
  mobile: string;
  headUrl: string;
  deptId: string;
  deptName: string;
  gender: number;
  status: number;
  superAdmin: number;
  createDate: string;
}

/** 字典分组：按 dictType 挂一组字典项 */
export interface DictGroup {
  dictType: string;
  dataList: { dictValue: string; dictLabel: string }[];
}

/** tab 标签项 */
export interface TabItem {
  label: string;
  value: string;
  /** 路由 meta 信息 */
  meta?: IObject;
}

export const useAppStore = defineStore("app", {
  state: () => ({
    /** app 数据是否就绪 */
    appIsReady: false,
    /** app 是否开始渲染内容 */
    appIsRender: false,
    /** 权限集合 */
    permissions: [] as string[],
    /** 用户信息 */
    user: {} as UserInfo,
    /** 字典集合 */
    dicts: [] as DictGroup[],
    /** 最终的路由集合 */
    routes: [] as RouteRecordRaw[],
    /** 菜单集合 */
    menus: [] as IObject[],
    /** url 对应标题 meta 信息 */
    routeToMeta: {} as IObject,
    /** tab 标签页集合 */
    tabs: [] as TabItem[],
    /** tab 当前焦点页 */
    activeTabName: "",
    /** 已关闭过的 tab（用于 keep-alive 失效判断） */
    closedTabs: [] as string[]
  }),
  actions: {
    /**
     * 登录后初始化：并行拉取菜单/权限/用户/字典，并合并服务端动态路由
     * @returns 动态路由集合（RouteRecordRaw[]）
     */
    initApp(): Promise<RouteRecordRaw[]> {
      return Promise.all([
        baseService.get("/sys/menu/nav"),
        baseService.get("/sys/menu/permissions"),
        baseService.get("/sys/user/info"),
        baseService.get("/sys/dict/type/all")
      ]).then(([menus, permissions, user, dicts]) => {
        if (user.code !== 0) {
          console.error("初始化用户数据错误", user.msg);
        }
        const [routes, routeToMeta] = mergeServerRoute(menus.data || [], getSysRouteMap());
        this.$patch({
          permissions: permissions.data || [],
          user: user.data || {},
          dicts: dicts.data || [],
          routeToMeta: routeToMeta || {},
          menus: []
        });
        return routes;
      });
    },
    /** 退出登录，清空运行时状态 */
    logout(): void {
      removeCache(CacheToken, true);
      this.$patch({
        permissions: [],
        user: {},
        dicts: [],
        menus: [],
        routes: [],
        tabs: [],
        activeTabName: ""
      });
    }
  }
});
