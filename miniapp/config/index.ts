import path from "path";

import { defineConfig, type UserConfigExport } from "@tarojs/cli";
import { UnifiedWebpackPluginV5 } from "weapp-tailwindcss/webpack";

// https://taro-docs.jd.com/docs/next/config#defineconfig-辅助函数
export default defineConfig<"webpack5">(async (merge) => {
  const baseConfig = {
    projectName: "miniapp",
    designWidth: 750,
    deviceRatio: {
      640: 2.34 / 2,
      750: 1,
      375: 2,
      828: 1.81 / 2,
    },
    sourceRoot: "src",
    outputRoot: `dist/${process.env.TARO_ENV}`,
    alias: {
      "@": path.resolve(__dirname, "..", "src"),
    },
    framework: "vue3",
    compiler: {
      type: "webpack5",
      // 关闭开发模式的依赖预编译，避免 Vue 被打包成两份
      prebundle: { enable: false },
    },
    cache: {
      enable: true, // Webpack 持久化缓存配置，建议开启。默认配置请参考：https://docs.taro.zone/docs/config-detail#cache
      // PostCSS 配置变更时使缓存失效
      buildDependencies: {
        postcss: [path.resolve(__dirname, "..", "postcss.config.mjs")],
      },
    },
    mini: {
      postcss: {
        pxtransform: {
          enable: true,
          config: {},
        },
      },
      webpackChain(chain) {
        chain.merge({
          plugin: {
            install: {
              plugin: UnifiedWebpackPluginV5,
              args: [
                {
                  appType: "taro",
                  cssEntries: [path.resolve(__dirname, "..", "src/app.css")],
                  rem2rpx: true,
                },
              ],
            },
          },
        });
      },
    },
  } satisfies UserConfigExport<"webpack5">;
  if (process.env.NODE_ENV === "development") {
    // 本地开发构建输出完整日志
    return merge({}, baseConfig, {
      logger: {
        quiet: false,
        stats: true,
      },
    });
  }
  return baseConfig;
});
