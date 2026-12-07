import anilistLogo from "@/assets/platforms/anilist.png";
import bangumiLogo from "@/assets/platforms/bangumi.png";
import filmarksLogo from "@/assets/platforms/filmarks.png";
import myAnimeListLogo from "@/assets/platforms/myanimelist.png";
import type { Platform } from "@/graphql/generated/graphql";

/**
 * 平台名称、图标与原始评分格式
 */
export interface PlatformConfig {
  name: string;
  logo?: string;
  /** 原始评分的满分 */
  scoreMax?: number;
  /** 原始评分显示的小数位数 */
  scoreDigits?: number;
}

const platformConfigs: Record<Platform, PlatformConfig> = {
  AniList: {
    name: "AniList",
    logo: anilistLogo,
    scoreMax: 100,
    scoreDigits: 0,
  },
  Bangumi: {
    name: "Bangumi",
    logo: bangumiLogo,
    scoreMax: 10,
    scoreDigits: 1,
  },
  MyAnimeList: {
    name: "MyAnimeList",
    logo: myAnimeListLogo,
    scoreMax: 10,
    scoreDigits: 2,
  },
  Filmarks: {
    name: "Filmarks",
    logo: filmarksLogo,
    scoreMax: 5,
    scoreDigits: 1,
  },
};

/**
 * 根据平台名称获取平台配置，不认识的平台只显示名称
 */
export function getPlatformConfig(platform: string): PlatformConfig {
  return platformConfigs[platform as Platform] ?? { name: platform };
}
