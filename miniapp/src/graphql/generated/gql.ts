/* eslint-disable */
import * as types from './graphql';



/**
 * Map of all GraphQL operations in the project.
 *
 * This map has several performance disadvantages:
 * 1. It is not tree-shakeable, so it will include all operations in the project.
 * 2. It is not minifiable, so the string of a GraphQL query will be multiple times inside the bundle.
 * 3. It does not support dead code elimination, so it will add unused operations.
 *
 * Therefore it is highly recommended to use the babel or swc plugin for production.
 * Learn more about it here: https://the-guild.dev/graphql/codegen/plugins/presets/preset-client#reducing-bundle-size
 */
type Documents = {
    "query GetHomeAnimeRows($currentYear: Int!, $currentSeason: Season!, $yearlyBestYear: Int!) {\n  seasonBest: animeList(year: $currentYear, season: $currentSeason, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  seasonPopular: animeList(\n    year: $currentYear\n    season: $currentSeason\n    pageSize: 12\n    sortBy: POPULARITY\n  ) {\n    content {\n      ...AnimeCard\n    }\n  }\n  yearlyBest: animeList(year: $yearlyBestYear, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  allTimeBest: animeList(pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nfragment AnimeCard on Anime {\n  animeId\n  title {\n    titleNative\n    titleCn\n  }\n  coverImage\n  averageScore\n}\n\nquery GetAnimeDetail($animeId: ID!) {\n  anime(animeId: $animeId) {\n    animeId\n    coverImage\n    startDate\n    averageScore\n    popularity\n    title {\n      titleNative\n      titleRomaji\n      titleEn\n      titleCn\n    }\n    mappings {\n      mappingId\n      ...MappingItem\n    }\n  }\n}\n\nfragment MappingItem on Mapping {\n  platformKey {\n    platform\n    platformId\n  }\n  rawScore\n  normalizedScore\n  rawPopularity\n  normalizedPopularity\n}\n\nquery GetSeasonAnime($year: Int!, $season: Season!) {\n  animeList(year: $year, season: $season, pageSize: 13) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nquery GetAnimeList($year: Int, $season: Season, $sortBy: SortBy, $pageNumber: Int!, $pageSize: Int!) {\n  animeList(\n    year: $year\n    season: $season\n    sortBy: $sortBy\n    pageNumber: $pageNumber\n    pageSize: $pageSize\n  ) {\n    content {\n      ...AnimeCard\n    }\n    pageInfo {\n      number\n      totalElements\n      totalPages\n    }\n  }\n}": typeof types.GetHomeAnimeRowsDocument,
};
const documents: Documents = {
    "query GetHomeAnimeRows($currentYear: Int!, $currentSeason: Season!, $yearlyBestYear: Int!) {\n  seasonBest: animeList(year: $currentYear, season: $currentSeason, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  seasonPopular: animeList(\n    year: $currentYear\n    season: $currentSeason\n    pageSize: 12\n    sortBy: POPULARITY\n  ) {\n    content {\n      ...AnimeCard\n    }\n  }\n  yearlyBest: animeList(year: $yearlyBestYear, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  allTimeBest: animeList(pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nfragment AnimeCard on Anime {\n  animeId\n  title {\n    titleNative\n    titleCn\n  }\n  coverImage\n  averageScore\n}\n\nquery GetAnimeDetail($animeId: ID!) {\n  anime(animeId: $animeId) {\n    animeId\n    coverImage\n    startDate\n    averageScore\n    popularity\n    title {\n      titleNative\n      titleRomaji\n      titleEn\n      titleCn\n    }\n    mappings {\n      mappingId\n      ...MappingItem\n    }\n  }\n}\n\nfragment MappingItem on Mapping {\n  platformKey {\n    platform\n    platformId\n  }\n  rawScore\n  normalizedScore\n  rawPopularity\n  normalizedPopularity\n}\n\nquery GetSeasonAnime($year: Int!, $season: Season!) {\n  animeList(year: $year, season: $season, pageSize: 13) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nquery GetAnimeList($year: Int, $season: Season, $sortBy: SortBy, $pageNumber: Int!, $pageSize: Int!) {\n  animeList(\n    year: $year\n    season: $season\n    sortBy: $sortBy\n    pageNumber: $pageNumber\n    pageSize: $pageSize\n  ) {\n    content {\n      ...AnimeCard\n    }\n    pageInfo {\n      number\n      totalElements\n      totalPages\n    }\n  }\n}": types.GetHomeAnimeRowsDocument,
};

/**
 * The graphql function is used to parse GraphQL queries into a document that can be used by GraphQL clients.
 */
export function graphql(source: "query GetHomeAnimeRows($currentYear: Int!, $currentSeason: Season!, $yearlyBestYear: Int!) {\n  seasonBest: animeList(year: $currentYear, season: $currentSeason, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  seasonPopular: animeList(\n    year: $currentYear\n    season: $currentSeason\n    pageSize: 12\n    sortBy: POPULARITY\n  ) {\n    content {\n      ...AnimeCard\n    }\n  }\n  yearlyBest: animeList(year: $yearlyBestYear, pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n  allTimeBest: animeList(pageSize: 12) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nfragment AnimeCard on Anime {\n  animeId\n  title {\n    titleNative\n    titleCn\n  }\n  coverImage\n  averageScore\n}\n\nquery GetAnimeDetail($animeId: ID!) {\n  anime(animeId: $animeId) {\n    animeId\n    coverImage\n    startDate\n    averageScore\n    popularity\n    title {\n      titleNative\n      titleRomaji\n      titleEn\n      titleCn\n    }\n    mappings {\n      mappingId\n      ...MappingItem\n    }\n  }\n}\n\nfragment MappingItem on Mapping {\n  platformKey {\n    platform\n    platformId\n  }\n  rawScore\n  normalizedScore\n  rawPopularity\n  normalizedPopularity\n}\n\nquery GetSeasonAnime($year: Int!, $season: Season!) {\n  animeList(year: $year, season: $season, pageSize: 13) {\n    content {\n      ...AnimeCard\n    }\n  }\n}\n\nquery GetAnimeList($year: Int, $season: Season, $sortBy: SortBy, $pageNumber: Int!, $pageSize: Int!) {\n  animeList(\n    year: $year\n    season: $season\n    sortBy: $sortBy\n    pageNumber: $pageNumber\n    pageSize: $pageSize\n  ) {\n    content {\n      ...AnimeCard\n    }\n    pageInfo {\n      number\n      totalElements\n      totalPages\n    }\n  }\n}"): typeof import('./graphql').GetHomeAnimeRowsDocument;


export function graphql(source: string) {
  return (documents as any)[source] ?? {};
}
