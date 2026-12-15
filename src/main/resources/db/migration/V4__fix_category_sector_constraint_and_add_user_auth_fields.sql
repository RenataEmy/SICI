-- V3 criou por engano a constraint da categoria na tabela de usuários.
-- Esta migration preserva o histórico do Flyway e restaura a relação correta.
ALTER TABLE tb_user DROP CONSTRAINT fk_tb_category_sector;

ALTER TABLE tb_category
    ADD CONSTRAINT fk_tb_category_sector
        FOREIGN KEY (sector_id)
            REFERENCES tb_sector(sector_id)
            ON DELETE SET NULL;

-- A senha será preenchida pelos fluxos de cadastro e seed da próxima etapa.
-- A coluna permanece temporariamente anulável para não invalidar usuários legados.
ALTER TABLE tb_user ADD COLUMN password VARCHAR(100);

ALTER TABLE tb_user
    ADD COLUMN active BOOLEAN NOT NULL DEFAULT TRUE;
