import Taro from "@tarojs/taro";

// 小程序页面栈的层数上限
const MAX_PAGE_STACK = 10;

/**
 * 打开普通页面，页面栈已满时改为替换当前页
 */
export const openPage = (url: string) => {
  if (Taro.getCurrentPages().length >= MAX_PAGE_STACK) {
    void Taro.redirectTo({ url });
  } else {
    void Taro.navigateTo({ url });
  }
};
