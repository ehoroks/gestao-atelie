-- Novo campo para faturamento pela data efetiva da conclusao.
ALTER TABLE vendas ADD COLUMN concluida_em TIMESTAMP;

-- Vendas anteriores a esta migration nao registravam a data de fechamento.
-- O backfill usa criado_em como aproximacao historica.
UPDATE vendas
SET concluida_em = criado_em
WHERE situacao IN ('CONCLUIDA', 'CANCELADA') AND concluida_em IS NULL;

CREATE INDEX IF NOT EXISTS idx_vendas_situacao_concluida_em
ON vendas (situacao, concluida_em);
