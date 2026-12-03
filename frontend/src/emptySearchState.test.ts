import { describe, expect, it } from 'vitest';
import { getEmptySearchState } from './emptySearchState';

describe('getEmptySearchState', () => {
  it('explains that production has no authorized marketplace data', () => {
    expect(getEmptySearchState({
      dataSource: 'NONE',
      statusMessage: 'No authorized provider integration is configured.',
    })).toEqual({
      title: 'No authorized marketplace data available',
      description: 'No authorized provider integration is configured.',
    });
  });

  it('keeps the normal no-match message for development fixture searches', () => {
    expect(getEmptySearchState({
      dataSource: 'DEVELOPMENT_FIXTURE',
      statusMessage: 'No products in the development sample catalog match this search.',
    })).toEqual({
      title: 'No close matches',
      description: 'Try a brand, category, or a simpler product name.',
    });
  });
});
