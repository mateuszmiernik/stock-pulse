import { z } from 'zod'

export const StockSchema = z.object({
  id: z.number().int().positive(),
  symbol: z.string(),
  name: z.string(),
  price: z.number().finite().nonnegative(),
  currency: z.string().regex(/^[A-Za-z]{3}$/),
})

export type Stock = z.infer<typeof StockSchema>