export default defineAppConfig({
  pages: [
    "pages/index/index",
    "pages/ranking/index",
    "pages/search/index",
    "pages/anime/index",
    "pages/list/index",
  ],
  window: {
    backgroundTextStyle: "light",
    navigationBarBackgroundColor: "#fff",
    navigationBarTitleText: "有希计划",
    navigationBarTextStyle: "black",
  },
  tabBar: {
    color: "#99a1af",
    selectedColor: "#101828",
    backgroundColor: "#ffffff",
    borderStyle: "black",
    list: [
      {
        pagePath: "pages/index/index",
        text: "首页",
        iconPath: "assets/tabbar/home.png",
        selectedIconPath: "assets/tabbar/home-active.png",
      },
      {
        pagePath: "pages/ranking/index",
        text: "榜单",
        iconPath: "assets/tabbar/ranking.png",
        selectedIconPath: "assets/tabbar/ranking-active.png",
      },
      {
        pagePath: "pages/search/index",
        text: "搜索",
        iconPath: "assets/tabbar/search.png",
        selectedIconPath: "assets/tabbar/search-active.png",
      },
    ],
  },
});
