# Cirinha Ateliê

Sistema web para apoiar a gestão de um pequeno ateliê de roupas feitas à mão. A aplicação reúne catálogo, estoque, vendas, clientes, encomendas e relatórios em uma interface acessada pelo navegador.

## Acessos

- **Aplicação:** [gestao-atelie-orpin.vercel.app](https://gestao-atelie-orpin.vercel.app)
- **Documentação final do sistema:** [Documentos/Cirinha Ateliê — documentação final do sistema.md](<Documentos/Cirinha Ateliê — documentação final do sistema.md>)
- **API:** [gestao-atelie-brcs.onrender.com](https://gestao-atelie-brcs.onrender.com)
- **Saúde da API:** [health check](https://gestao-atelie-brcs.onrender.com/actuator/health)
- **Protótipo no Figma:** [abrir protótipo](https://www.figma.com/proto/G11JyDS2Je7UZN1CiwnstD/Untitled?node-id=0-1&t=FXsMce8kGfhSbJDq-1)
- **Materiais e validação no Google Drive:** [abrir pasta](https://drive.google.com/drive/folders/1M-Qgs_vqO21xj2suu5uTPPz3KIr8-BeN?usp=sharing)

## Funcionalidades

- Login com autenticação JWT e perfis de acesso.
- Cadastro e consulta de produtos, categorias, clientes e insumos.
- Controle de estoque com entradas, saídas, ajustes justificados e histórico de movimentações.
- Registro de vendas com itens, desconto monetário, forma de pagamento, cancelamento e resumo/comprovante.
- Registro e acompanhamento de encomendas.
- Painel com indicadores de vendas, faturamento, estoque baixo e encomendas pendentes.
- Relatórios de vendas, faturamento e produtos mais vendidos.
- Cálculo de preço sugerido com materiais, custos indiretos e margem de lucro.

O histórico de compras e encomendas do cliente ainda não está consolidado em uma única tela. As fotos enviadas são armazenadas no filesystem efêmero do serviço gratuito do Render e podem desaparecer após reinício, suspensão ou novo deploy. A documentação final detalha essas limitações e o estado de cada requisito.

## Arquitetura

O sistema segue uma arquitetura cliente-servidor em três componentes: frontend web, API e banco de dados.

```text
Pessoa usuária (navegador)
        │
        ▼
Frontend web — Vue 3 + Vuetify
        │ HTTPS — API REST / JSON + JWT
        ▼
Backend — Java 21 + Spring Boot
  ├── Autenticação e autorização
  ├── Catálogo e estoque
  ├── Vendas e clientes
  ├── Encomendas e relatórios
  └── Persistência e migrações Flyway
        │ JDBC / SSL
        ▼
Banco de dados — PostgreSQL
```

O frontend apresenta as telas e chama a API. O backend valida as requisições, aplica permissões e regras de negócio e consulta ou atualiza os dados. O JWT identifica sessões autenticadas; o Flyway aplica as migrações do esquema durante a inicialização da API.

### Hospedagem

| Componente | Hospedagem |
|---|---|
| Frontend Vue | Vercel |
| API Spring Boot | Render |
| PostgreSQL | Supabase |

## Estrutura do repositório

- `Frontend/` — aplicação web Vue.
- `Backend/` — API Spring Boot, migrações e testes automatizados.
- `Documentos/` — documentação do projeto e diagramas.

## Documentação

A [documentação final](<Documentos/Cirinha Ateliê — documentação final do sistema.md>) registra requisitos e suas situações, arquitetura implementada, testes, implantação, validação, limitações conhecidas e próximos passos. Os demais materiais acadêmicos e diagramas estão em `Documentos/` e na [pasta compartilhada do Drive](https://drive.google.com/drive/folders/1M-Qgs_vqO21xj2suu5uTPPz3KIr8-BeN?usp=sharing).

## Equipe

- Edonisio
- Gustavo
- André Felipe
- Felipe Araújo
