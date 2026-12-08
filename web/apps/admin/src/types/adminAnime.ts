import type { PlatformKey } from "@pjyk-web/shared/types/platformKey.ts";

export interface AnimeTitles {
  titleNative: string;
  titleRomaji: string;
  titleEn: string;
  titleCn: string;
}

export interface AdminAnime {
  animeId: number;
  title: AnimeTitles;
  coverImage: string;
  startDate: string;
  averageScore: number;
  reviewStatus: ReviewStatus;
  mappings: AdminMapping[];
}

export interface AdminMapping {
  mappingId: number;
  animeId: number | null;
  platformKey: PlatformKey;
  rawScore: number;
  mappingInfo: MappingInfo;
}

/** 平台搜索结果：mappingId 和 animeId 为库中已有条目的值，没有时为 null。 */
export interface MappingSearchResult {
  platformKey: PlatformKey;
  rawScore: number | null;
  mappingInfo: MappingInfo;
  mappingId: number | null;
  animeId: number | null;
}

export interface MappingInfo {
  title: AnimeTitles;
  coverImage: string;
  startDate: string;
}

export type ReviewStatus = "PENDING" | "APPROVED" | "REJECTED";

export type Season = "WINTER" | "SPRING" | "SUMMER" | "FALL";
