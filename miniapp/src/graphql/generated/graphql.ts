/* eslint-disable */
/** Internal type. DO NOT USE DIRECTLY. */
type Exact<T extends { [key: string]: unknown }> = { [K in keyof T]: T[K] };
/** Internal type. DO NOT USE DIRECTLY. */
export type Incremental<T> = T | { [P in keyof T]?: P extends ' $fragmentName' | '__typename' ? T[P] : never };
import type { DocumentTypeDecoration } from '@graphql-typed-document-node/core';
export type Season =
  | 'FALL'
  | 'SPRING'
  | 'SUMMER'
  | 'WINTER';

export type GetHomeAnimeRowsQueryVariables = Exact<{
  currentYear: number;
  currentSeason: Season;
  yearlyBestYear: number;
}>;


export type GetHomeAnimeRowsQuery = { seasonBest: { content: Array<{ animeId: number, coverImage: string | null, averageScore: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, seasonPopular: { content: Array<{ animeId: number, coverImage: string | null, averageScore: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, yearlyBest: { content: Array<{ animeId: number, coverImage: string | null, averageScore: number | null, title: { titleNative: string | null, titleCn: string | null } }> }, allTimeBest: { content: Array<{ animeId: number, coverImage: string | null, averageScore: number | null, title: { titleNative: string | null, titleCn: string | null } }> } };

export type AnimeCardFragment = { animeId: number, coverImage: string | null, averageScore: number | null, title: { titleNative: string | null, titleCn: string | null } };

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
export const AnimeCardFragmentDoc = new TypedDocumentString(`
    fragment AnimeCard on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
}
    `, {"fragmentName":"AnimeCard"}) as unknown as TypedDocumentString<AnimeCardFragment, unknown>;
export const GetHomeAnimeRowsDocument = new TypedDocumentString(`
    query GetHomeAnimeRows($currentYear: Int!, $currentSeason: Season!, $yearlyBestYear: Int!) {
  seasonBest: animeList(year: $currentYear, season: $currentSeason, pageSize: 12) {
    content {
      ...AnimeCard
    }
  }
  seasonPopular: animeList(
    year: $currentYear
    season: $currentSeason
    pageSize: 12
    sortBy: POPULARITY
  ) {
    content {
      ...AnimeCard
    }
  }
  yearlyBest: animeList(year: $yearlyBestYear, pageSize: 12) {
    content {
      ...AnimeCard
    }
  }
  allTimeBest: animeList(pageSize: 12) {
    content {
      ...AnimeCard
    }
  }
}
    fragment AnimeCard on Anime {
  animeId
  title {
    titleNative
    titleCn
  }
  coverImage
  averageScore
}`) as unknown as TypedDocumentString<GetHomeAnimeRowsQuery, GetHomeAnimeRowsQueryVariables>;