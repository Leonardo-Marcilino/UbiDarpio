-- =============================================================
-- UbiDarpio - ajuste no banco para as telas de Atendimento e UbiChef
--
-- Como usar: abra o phpMyAdmin, clique no banco "ubidarpio",
-- vá na aba "SQL", cole este arquivo e clique em "Executar".
-- Rode UMA vez só (se rodar de novo, o MySQL avisa que as colunas já existem).
--
-- O resto já existe no banco do time:
--   - status do pedido: ENUM PENDENTE, EM_PREPARO, PRONTO, FINALIZADO, CANCELADO
--   - forma de pagamento: tabela "pagamentos"
-- =============================================================

-- Novas colunas na tabela de pedidos
--    nome_cliente -> nome que o atendente digita (opcional)
--    observacao   -> ex.: "Sem cebola"
ALTER TABLE pedidos
    ADD COLUMN nome_cliente VARCHAR(100) NULL,
    ADD COLUMN observacao VARCHAR(255) NULL;
