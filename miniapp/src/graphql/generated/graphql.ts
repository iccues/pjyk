/* eslint-disable */
/** Internal type. DO NOT USE DIRECTLY. */
type Exact<T extends { [key: string]: unknown }> = { [K in keyof T]: T[K] };
/** Internal type. DO NOT USE DIRECTLY. */
export type Incremental<T> = T | { [P in keyof T]?: P extends ' $fragmentName' | '__typename' ? T[P] : never };
import type { DocumentTypeDecoration } from '@graphql-typed-document-node/core';
export type Platform =
  | 'AniList'
  | 'Bangumi'
  | 'Filmarks'
  | 'MyAnimeList';

export type Season =
  | 'FALL'
  | 'SPRING'
  | 'SUMMER'
  | 'WINTER';

export type SortBy =
  | 'POPULARITY'
  | 'SCORE';

export type GetHomeAnimeRowsQueryVariables = Exact<{
  currentYear: number;
  currentSeason: Season;
  yearlyBestYear: number;
}>;


export type GetHomeAnimeRowsQuery = { seasonBest: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, seasonPopular: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, yearlyBest: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, allTimeBest: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }> } };

export type AnimeItemFragment = { animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } };

export type GetAnimeDetailQueryVariables = Exact<{
  animeId: string;
}>;


export type GetAnimeDetailQuery = { anime: { animeId: string, coverImage: string | null, startDate: string | null, averageScore: number | null, popularity: number | null, title: { titleNative: string | null, titleRomaji: string | null, titleEn: string | null, titleCn: string | null }, mappings: Array<{ mappingId: string, rawScore: number | null, normalizedScore: number | null, rawPopularity: number | null, normalizedPopularity: number | null, platformKey: { platform: Platform, platformId: string } }> } | null };

export type MappingItemFragment = { rawScore: number | null, normalizedScore: number | null, rawPopularity: number | null, normalizedPopularity: number | null, platformKey: { platform: Platform, platformId: string } };

export type GetSeasonAnimeQueryVariables = Exact<{
  year: number;
  season: Season;
}>;


export type GetSeasonAnimeQuery = { animeList: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }> } };

export type GetAnimeListQueryVariables = Exact<{
  year?: number | null | undefined;
  season?: Season | null | undefined;
  sortBy?: SortBy | null | undefined;
  pageNumber: number;
  pageSize: number;
}>;


export type GetAnimeListQuery = { animeList: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }>, pageInfo: { number: number, totalElements: number, totalPages: number } } };

export type GetAnimeListBySearchQueryVariables = Exact<{
  keyword: string;
  pageNumber: number;
  pageSize: number;
}>;


export type GetAnimeListBySearchQuery = { animeListBySearch: { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }>, pageInfo: { number: number, totalElements: number, totalPages: number } } };

export type AnimeListFragment = { content: Array<{ animeId: string, coverImage: string | null, averageScore: number | null, startDate: string | null, popularity: number | null, title: { titleNative: string | null, titleCn: string | null } }>, pageInfo: { number: number, totalElements: number, totalPages: number } };

export class TypedDocumentString<TResult, TVariables>
  extends String
  implements DocumentTypeDecoration<TResult, TVariables>
{
  __apiType?: NonNullable<DocumentTypeDecoration<TResult, TVariables>['__apiType']>;
  private value: string;
  public __meta__?: Record<string, any> | undefined;

  constructor(value: string, __meta__?: Record<string, any> | undefined) {
    super(value);
    this.value = value;
    this.__meta__ = __meta__;
  }

  override toString(): string & DocumentTypeDecoration<TResult, TVariables> {
    return this.value;
  }
}
export const MappingItemFragmentDoc = new TypedDocumentString(`
    fragment MappingItem on Mapping {
  platformKey {
    platform
    platformId
  }
  rawScore
  normalizedScore
  rawPopularity
  normalizedPopularity
}
    `, {"fragmentName":"MappingItem"}) as unknown as TypedDocumentString<MappingItemFragment, unknown>;
export const AnimeItemFragmentDoc = new TypedDocumentString(`
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}
    `, {"fragmentName":"AnimeItem"}) as unknown as TypedDocumentString<AnimeItemFragment, unknown>;
export const AnimeListFragmentDoc = new TypedDocumentString(`
    fragment AnimeList on AnimePage {
  content {
    ...AnimeItem
  }
  pageInfo {
    number
    totalElements
    totalPages
  }
}
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}`, {"fragmentName":"AnimeList"}) as unknown as TypedDocumentString<AnimeListFragment, unknown>;
export const GetHomeAnimeRowsDocument = new TypedDocumentString(`
    query GetHomeAnimeRows($currentYear: Int!, $currentSeason: Season!, $yearlyBestYear: Int!) {
  seasonBest: animeList(year: $currentYear, season: $currentSeason, pageSize: 12) {
    content {
      ...AnimeItem
    }
  }
  seasonPopular: animeList(
    year: $currentYear
    season: $currentSeason
    pageSize: 12
    sortBy: POPULARITY
  ) {
    content {
      ...AnimeItem
    }
  }
  yearlyBest: animeList(year: $yearlyBestYear, pageSize: 12) {
    content {
      ...AnimeItem
    }
  }
  allTimeBest: animeList(pageSize: 12) {
    content {
      ...AnimeItem
    }
  }
}
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}`) as unknown as TypedDocumentString<GetHomeAnimeRowsQuery, GetHomeAnimeRowsQueryVariables>;
export const GetAnimeDetailDocument = new TypedDocumentString(`
    query GetAnimeDetail($animeId: ID!) {
  anime(animeId: $animeId) {
    animeId
    coverImage
    startDate
    averageScore
    popularity
    title {
      titleNative
      titleRomaji
      titleEn
      titleCn
    }
    mappings {
      mappingId
      ...MappingItem
    }
  }
}
    fragment MappingItem on Mapping {
  platformKey {
    platform
    platformId
  }
  rawScore
  normalizedScore
  rawPopularity
  normalizedPopularity
}`) as unknown as TypedDocumentString<GetAnimeDetailQuery, GetAnimeDetailQueryVariables>;
export const GetSeasonAnimeDocument = new TypedDocumentString(`
    query GetSeasonAnime($year: Int!, $season: Season!) {
  animeList(year: $year, season: $season, pageSize: 13) {
    content {
      ...AnimeItem
    }
  }
}
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}`) as unknown as TypedDocumentString<GetSeasonAnimeQuery, GetSeasonAnimeQueryVariables>;
export const GetAnimeListDocument = new TypedDocumentString(`
    query GetAnimeList($year: Int, $season: Season, $sortBy: SortBy, $pageNumber: Int!, $pageSize: Int!) {
  animeList(
    year: $year
    season: $season
    sortBy: $sortBy
    pageNumber: $pageNumber
    pageSize: $pageSize
  ) {
    ...AnimeList
  }
}
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}
fragment AnimeList on AnimePage {
  content {
    ...AnimeItem
  }
  pageInfo {
    number
    totalElements
    totalPages
  }
}`) as unknown as TypedDocumentString<GetAnimeListQuery, GetAnimeListQueryVariables>;
export const GetAnimeListBySearchDocument = new TypedDocumentString(`
    query GetAnimeListBySearch($keyword: String!, $pageNumber: Int!, $pageSize: Int!) {
  animeListBySearch(
    keyword: $keyword
    pageNumber: $pageNumber
    pageSize: $pageSize
  ) {
    ...AnimeList
  }
}
    fragment AnimeItem on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
  startDate
  popularity
}
fragment AnimeList on AnimePage {
  content {
    ...AnimeItem
  }
  pageInfo {
    number
    totalElements
    totalPages
  }
}`) as unknown as TypedDocumentString<GetAnimeListBySearchQuery, GetAnimeListBySearchQueryVariables>;