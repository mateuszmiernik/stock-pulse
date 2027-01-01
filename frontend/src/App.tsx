import { useState } from 'react'
import { StockList } from './components/StockList'
import './App.css'

export default function App() {
  const [selectedId, setSelectedId] = useState<number | null>(null);

  return (
    <main className="mx-auto max-w-4xl space-y-8 p-6">
      <header className="space-y-2">
        <h1 className="text-3xl font-bold">Stock Pulse</h1>
        <p>Last prices saved in the application. Data may be delayed.</p>
      </header>

      <StockList onSelect={setSelectedId} />

      {selectedId === null ? (
        <p>Select a stock to view its details.</p>
      ) : (
        <p>placeholder for Stock Details</p>
      )}
    </main>
  )
}
