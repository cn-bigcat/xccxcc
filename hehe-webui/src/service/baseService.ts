import { IHttpResponse, IObject } from "@/types/interface";
import http from "../utils/http";

/**
 * 常用CRUD（泛型 T 为 data 的类型，默认 any，与旧调用完全兼容）
 */
export default {
  /**
   * 删除
   * @param path
   * @param params
   * @returns
   */
  delete<T = any>(path: string, params?: IObject): Promise<IHttpResponse<T>> {
    return http<T>({
      url: path,
      data: params,
      method: "DELETE"
    });
  },
  get<T = any>(path: string, params?: IObject, headers?: IObject): Promise<IHttpResponse<T>> {
    return http<T>({
      url: path,
      params,
      headers,
      method: "GET"
    });
  },
  put<T = any>(path: string, params?: IObject, headers?: IObject): Promise<IHttpResponse<T>> {
    return http<T>({
      url: path,
      data: params,
      headers: {
        "Content-Type": "application/json;charset=UTF-8",
        ...headers
      },
      method: "PUT"
    });
  },
  /**
   * 通用post方法
   * @param path
   * @param body
   * @returns
   */
  post<T = any>(path: string, body?: IObject, headers?: IObject): Promise<IHttpResponse<T>> {
    return http<T>({
      url: path,
      method: "post",
      headers: {
        "Content-Type": "application/json;charset=UTF-8",
        ...headers
      },
      data: body
    });
  }
};
