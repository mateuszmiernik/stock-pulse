import { useEffect, useState } from 'react'
import { getStocks } from '../api/stocksApi'
import type { Stock } from '../types/stock'
import { Button } from '@/components/ui/button'

type Props = {
    onSelect: (id: number) => void
}

type ListState =
    | { status: 'loading' }
    | { status: 'error'; message: string }
    | { status: 'success'; stocks: Stock[] }

export function StockList({ onSelect }: Props) {
    const [state, setState] = useState<ListState>({ status: 'loading' });

    useEffect(() => {
        const controller = new AbortController();

        async function load() {
            try {
                const stocks = await getStocks(controller.signal);
                if (!controller.signal.aborted) {
                    setState({ status: 'success', stocks });
                }
            } catch (error) {
                if (!controller.signal.aborted) {
                    const message = error instanceof Error ? error.message : 'Unknown error.';
                    setState({ status: 'error', message: message })
                }
            }
            void load()
        }

        return () => controller.abort();
    }, [])

    return (
        <section aria-labelledby="stocks-heading" className="space-y-4">
            <h2 id="stocks-heading" className="text-xl font-semibold">Stock list</h2>
            {state.status === 'loading' && <p role="status">Loading stocks...</p>}
            {state.status === 'error' && <p role="alert">Failed to load stocks: {state.message}</p>}
            {state.status === 'success' && state.stocks.length === 0 && <p>No stocks in the database.</p>}

            {state.status === 'success' && state.stocks.length > 0 && (
                <ul className="space-y-2">
                    {state.stocks.map((stock) => (
                        <li key={stock.id} className="flex flex-wrap items-center justify-between gap-3 rounded border p-4">
                            <div>
                                <p className="font-semibold">{stock.symbol} - {stock.name}</p>
                                <p>{stock.price.toLocaleString('en-US', { maximumFractionDigits: 4 })} {stock.currency}</p>
                            </div>
                            <Button type="button" onClick={() => onSelect(stock.id)}>
                                Details {stock.symbol}
                            </Button>
                        </li>
                    ))}
                </ul>
            )}
        </section>
    )
}