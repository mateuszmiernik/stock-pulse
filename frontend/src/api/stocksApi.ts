import { StockSchema } from '../types/stock'
import type { Stock } from '../types/stock'


function parseStock(value: unknown): Stock {
    const result = StockSchema.safeParse(value);

  if (!result.success) {
    throw new Error('Invalid stock data received from the server.');
  }

  return result.data
}

async function getJson(path: string, signal?: AbortSignal): Promise<unknown> {
  const response = await fetch(path, { signal })
  if (!response.ok) {
    throw new Error(`Server returned HTTP ${response.status}.`);
  }
  return response.json() as Promise<unknown>;
}

export async function getStocks(signal?: AbortSignal): Promise<Stock[]> {
    const data = await getJson('/api/v1/stocks', signal);
    if (!Array.isArray(data)) {
      throw new Error('Server did not return a stock list.')
    }
    return data.map(parseStock);
}

export async function getStock(id: number, signal?: AbortSignal): Promise<Stock> {
  const data = await getJson(`/api/v1/stocks/${encodeURIComponent(id)}`, signal);
  return parseStock(data);
}