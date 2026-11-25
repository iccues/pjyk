import anilistLogo from "@/assets/platforms/anilist.png";
import bangumiLogo from "@/assets/platforms/bangumi.png";
import myAnimeListLogo from "@/assets/platforms/myanimelist.png";
import type { Platform } from "@/graphql/generated/graphql";

/**
 * 平台名称与图标
 */
export interface PlatformConfig {
  name: string;
  logo?: string;
}

const platformConfigs: Record<Platform, PlatformConfig> = {
  AniList: {
    name: "AniList",
    logo: anilistLogo,
  },
  Bangumi: {
    name: "Bangumi",
    logo: bangumiLogo,
  },
  MyAnimeList: {
    name: "MyAnimeList",
    logo: myAnimeListLogo,
  },
};

/**
 * 根据平台名称获取平台配置，不认识的平台只显示名称
 */
export function getPlatformConfig(platform: string): PlatformConfig {
  return platformConfigs[platform as Platform] ?? { name: platform };
}
