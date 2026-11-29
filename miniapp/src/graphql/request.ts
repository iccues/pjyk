import Taro from "@tarojs/taro";

import type { TypedDocumentString } from "./generated/graphql";

const GRAPHQL_URL = "https://www.yukiani.cn/api/graphql";

interface GraphQLResponse<TResult> {
  data?: TResult | null;
  errors?: { message: string; extensions?: { classification?: string } }[];
}

/**
 * 请求错误类型：网络异常、服务端错误、资源不存在
 */
export type RequestErrorKind = "network" | "server" | "notFound";

type RequestError = Error & { kind?: RequestErrorKind };

// 创建带错误类型的 Error
const createError = (message: string, kind: RequestErrorKind): RequestError => {
  const error: RequestError = new Error(message);
  error.kind = kind;
  return error;
};

async function send<TResult, TVariables>(
  document: TypedDocumentString<TResult, TVariables>,
  variables: TVariables,
): Promise<TResult> {
  let res: Taro.request.SuccessCallbackResult<GraphQLResponse<TResult> | string | undefined>;
  try {
    res = await Taro.request({
      url: GRAPHQL_URL,
      method: "POST",
      header: { "content-type": "application/json" },
      data: { query: document.toString(), variables },
      timeout: 15000,
    });
  } catch {
    throw createError("网络连接失败", "network");
  }

  const body = res.data;
  if (res.statusCode !== 200 || typeof body !== "object") {
    throw createError(`服务暂时不可用（${res.statusCode}）`, "network");
  }

  const [firstError] = body.errors ?? [];
  if (firstError) {
    const kind = firstError.extensions?.classification === "NOT_FOUND" ? "notFound" : "server";
    throw createError(firstError.message, kind);
  }

  if (!body.data) throw createError("服务返回了空数据", "server");

  return body.data;
}

/**
 * 通过 Taro.request 发送 GraphQL 查询
 *
 * 网络失败、HTTP 状态码异常或响应带 errors 时 reject 并输出到控制台，错误类型用 requestErrorKind 取出。
 */
export async function request<TResult, TVariables>(
  document: TypedDocumentString<TResult, TVariables>,
  variables: TVariables,
): Promise<TResult> {
  try {
    return await send(document, variables);
  } catch (e) {
    console.error("GraphQL 请求失败", e, variables);
    throw e;
  }
}

/**
 * 取出请求错误的类型，其他错误按服务端错误处理
 */
export function requestErrorKind(error: unknown): RequestErrorKind {
  return (error as RequestError | null | undefined)?.kind ?? "server";
}
