export type EmptySearchResult = {
  dataSource: string;
  statusMessage: string;
};

export type EmptySearchState = {
  title: string;
  description: string;
};

export function getEmptySearchState(result: EmptySearchResult): EmptySearchState {
  if (result.dataSource === 'NONE') {
    return {
      title: 'No authorized marketplace data available',
      description: result.statusMessage,
    };
  }

  return {
    title: 'No close matches',
    description: 'Try a brand, category, or a simpler product name.',
  };
}
