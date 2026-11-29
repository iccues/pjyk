import { cacheExchange, Client, fetchExchange, mapExchange } from "@urql/vue";

export const client = new Client({
  url: "/api/graphql",
  preferGetMethod: false,
  exchanges: [
    cacheExchange,
    // 请求出错时输出到控制台
    mapExchange({
      onError(error, operation) {
        console.error("GraphQL 请求失败", error, operation.variables);
      },
    }),
    fetchExchange,
  ],
});
