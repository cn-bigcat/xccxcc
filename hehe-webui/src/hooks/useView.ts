import app from "@/constants/app";
import { EMitt } from "@/constants/enum";
import { IObject, PageResult } from "@/types/interface";
import baseService from "@/service/baseService";
import { getToken } from "@/utils/cache";
import emits from "@/utils/emits";
import { checkPermission, getDictLabel } from "@/utils/utils";
import qs from "qs";
import { reactive } from "vue";
import { onActivated, onMounted } from "vue";
import { useAppStore } from "@/store";
import { ElMessage, ElMessageBox } from "element-plus";

/** 列表页状态的数据部分（useView 补全默认值后的完整结构） */
export interface ViewState {
  /** 数据列表接口地址 */
  getDataListURL: string;
  /** 数据列表接口是否分页 */
  getDataListIsPage: boolean;
  /** 删除接口地址 */
  deleteURL: string;
  /** 删除是否批量 */
  deleteIsBatch: boolean;
  /** 批量删除按哪个字段标记（如 id） */
  deleteIsBatchKey: string;
  /** 导出接口地址 */
  exportURL: string;
  /** 查询条件 */
  dataForm: IObject;
  /** 排序 asc/desc */
  order: string;
  /** 排序字段 */
  orderField: string;
  /** 当前页码 */
  page: number;
  /** 每页条数 */
  limit: number;
  /** 总条数 */
  total: number;
  /** 数据列表 */
  dataList: IObject[];
  /** 数据列表 loading 状态 */
  dataListLoading: boolean;
  /** 数据列表多选项 */
  dataListSelections: IObject[];
}

/** useView 提供的通用方法集 */
export interface ViewFns {
  /** 检查权限 */
  hasPermission: (key: string) => boolean;
  /** 获取字典名称 */
  getDictLabel: (dictType: string, dictValue: number) => string | number;
  /** 查询列表记录 */
  query: () => void;
  /** 搜索（重置页码后查询） */
  getDataList: () => void;
  /** 删除，resolve 为是否真正执行了删除 */
  deleteHandle: (id?: number | string) => Promise<boolean>;
  /** 导出 */
  exportHandle: () => void;
  /** 列表多选事件 */
  dataListSelectionChangeHandle: (list: IObject[]) => void;
  /** 列表排序事件 */
  dataListSortChangeHandle: (data: { order?: string; prop?: string }) => void;
  /** 切换每页显示数量 */
  pageSizeChangeHandle: (pageSize: number) => void;
  /** 切换当前页码 */
  pageCurrentChangeHandle: (pageIndex: number) => void;
}

/** 默认值（与旧版行为一致：进页面即查一次列表） */
const DEFAULTS: ViewState = {
  getDataListURL: "",
  getDataListIsPage: false,
  deleteURL: "",
  deleteIsBatch: false,
  deleteIsBatchKey: "id",
  exportURL: "",
  dataForm: {},
  order: "",
  orderField: "",
  page: 1,
  limit: 10,
  total: 0,
  dataList: [],
  dataListLoading: false,
  dataListSelections: []
};

/**
 * 通用列表页业务（查询/分页/排序/多选/删除/导出）
 * 传入页面配置（缺省项由 useView 补全），返回带通用方法的响应式 state，
 * 页面模板直接 `state.xxx` 取数据、调方法。
 *
 * @param options 页面配置（含页面自己的扩展字段，类型会被完整保留）
 */
const useView = <T extends Partial<ViewState> & IObject>(options: T): T & ViewState & ViewFns => {
  const store = useAppStore();

  const state = reactive({
    ...DEFAULTS,
    ...options
  }) as unknown as T & ViewState;

  /** 查询列表 */
  const query = () => {
    if (!state.getDataListURL) {
      return;
    }
    state.dataListLoading = true;
    baseService
      .get<PageResult<IObject> | IObject[]>(state.getDataListURL, {
        order: state.order,
        orderField: state.orderField,
        page: state.getDataListIsPage ? state.page : null,
        limit: state.getDataListIsPage ? state.limit : null,
        ...state.dataForm
      })
      .then((res) => {
        state.dataListLoading = false;
        if (state.getDataListIsPage) {
          const pageData = res.data as PageResult<IObject> | undefined;
          state.dataList = pageData?.records ?? [];
          // 后端 Long 统一序列化为字符串（防 JS 精度丢失），total 需转回数字，
          // 否则 el-pagination 视其为未传而不渲染
          state.total = Number(pageData?.total ?? 0);
          return;
        }
        state.dataList = res.data as IObject[];
        state.total = 0;
      })
      .catch(() => {
        state.dataListLoading = false;
      });
  };

  /** 删除确认并执行 */
  const deleteHandle = (id?: number | string): Promise<boolean> => {
    if (state.deleteIsBatch && !id && state.dataListSelections.length <= 0) {
      ElMessage.warning({
        message: "请选择操作项",
        duration: 500
      });
      return Promise.resolve(false);
    }
    return ElMessageBox.confirm("确定进行[删除]操作?", "提示", {
      confirmButtonText: "确定",
      cancelButtonText: "取消",
      type: "warning"
    })
      .then(() => {
        const ids = state.deleteIsBatch
          ? id
            ? [id]
            : state.dataListSelections.map((item) => item[state.deleteIsBatchKey])
          : {};
        return baseService.delete(
          `${state.deleteURL}${state.deleteIsBatch ? "" : "/" + id}`,
          ids as IObject
        );
      })
      .then(() => {
        ElMessage.success({
          message: "成功",
          duration: 500,
          onClose: () => {
            query();
          }
        });
        return true;
      })
      .catch(() => {
        // 取消或失败：拦截器已统一弹错
        return false;
      });
  };

  const viewFns: ViewFns = {
    hasPermission(key: string) {
      return checkPermission(store.permissions as string[], key);
    },
    getDictLabel(dictType: string, dictValue: number) {
      return getDictLabel(store.dicts as IObject[], dictType, dictValue);
    },
    query,
    // 搜索
    getDataList() {
      state.page = 1;
      query();
    },
    // 多选
    dataListSelectionChangeHandle(val: IObject[]) {
      state.dataListSelections = val;
    },
    // 排序
    dataListSortChangeHandle(data: { order?: string; prop?: string }) {
      if (!data.order || !data.prop) {
        state.order = "";
        state.orderField = "";
        return;
      }
      state.order = data.order.replace(/ending$/, "");
      state.orderField = data.prop.replace(/([A-Z])/g, "_$1").toLowerCase();
      query();
    },
    // 分页, 每页条数
    pageSizeChangeHandle(val: number) {
      state.page = 1;
      state.limit = val;
      query();
    },
    // 分页, 当前页
    pageCurrentChangeHandle(val: number) {
      state.page = val;
      query();
    },
    deleteHandle,
    // 导出（token 随 URL 下发，后端导出接口只认 query 传参）
    exportHandle() {
      window.location.href = `${app.api}${state.exportURL}?${qs.stringify({
        ...state.dataForm,
        token: getToken()
      })}`;
    }
  };

  onMounted(() => {
    query();
  });

  onActivated(() => {
    if (store.closedTabs.includes(store.activeTabName)) {
      // 如果当前打开的tab页面是之前已经关闭过的，会存在keep-alive缓存
      // 这里采用临时刷新页面解决方案
      // 待vue官方开放缓存策略后再行实现 https://github.com/vuejs/vue-next/pull/4339
      store.$patch({
        closedTabs: store.closedTabs.filter((x) => x !== store.activeTabName)
      });
      emits.emit(EMitt.OnReloadTabPage);
    }
  });

  Object.assign(state, viewFns);

  return state as T & ViewState & ViewFns;
};

export default useView;
