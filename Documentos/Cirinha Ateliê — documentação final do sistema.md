# Cirinha Ateliê — documentação final do sistema

**Versão:** 3.0 — atualização da Entrega 2 **Data:** 1 de dezembro de 2026 **Equipe:** Edonisio, Gustavo, André Felipe e Felipe Araújo **Repositório:** ehoroks/gestao-atelie

Esta versão conserva os requisitos, as histórias de usuário, os processos de elicitação e os diagramas conceituais da Entrega 2, e atualiza a arquitetura e a implantação para o sistema final.

## Histórico de versões

| Versão | Data | Alterações |
| --- | --- | --- |
| 1.0 | 12/09/2026 | Requisitos funcionais e não funcionais, descrição do sistema, objetivos e elicitação. |
| 1.1 | 14/09/2026 | Histórias de usuário, revisão após entrevista e registro da entrevista. |
| 2.0 | 06/10/2026 | Diagrama de classes, explicação dos diagramas de atividade e arquitetura planejada. |
| 3.0 | 01/12/2026 | Atualização para o sistema implementado: validação dos requisitos, arquitetura implantada, testes, deploy, limitações e próximos passos. |

## 1. Introdução

### 1.1 Contexto e problema

O Cirinha Ateliê é um sistema web para apoiar a gestão de um pequeno ateliê que produz e vende peças de roupa feitas à mão. O projeto responde à necessidade de substituir controles manuais dispersos por registros organizados de produtos, estoque, vendas, clientes e encomendas.

### 1.2 Objetivos

- Centralizar o catálogo de peças, categorias e insumos.
- Registrar entradas, saídas e ajustes de estoque com histórico.
- Apoiar o registro e o acompanhamento de vendas e encomendas.
- Apresentar indicadores e relatórios de operação e faturamento.
- Calcular um preço sugerido considerando materiais, custos indiretos e margem.
- Oferecer uma interface web objetiva, com navegação adequada à rotina do ateliê.

### 1.3 Público-alvo

A usuária principal é a proprietária do ateliê. Projetamos a interface para uma pessoa com pouca familiaridade com sistemas digitais e necessidade de leitura confortável. O backend também reconhece o perfil ATENDENTE, com permissões diferentes das do perfil ADMIN.

### 1.4 Glossário

| Termo | Significado |
| --- | --- |
| RF | Requisito funcional. |
| RNF | Requisito não funcional. |
| HU | História de usuário. |
| API REST | Interface HTTP usada pelo frontend para acessar as operações do backend. |
| Insumo | Material usado na produção, como tecido, linha ou aviamentos. |
| Flyway | Ferramenta que aplica e registra as migrações do esquema do banco. |

## 2. Levantamento e escopo

### 2.1 Técnicas de elicitação

Na Entrega 2, realizamos uma entrevista semiestruturada com a proprietária, acompanhada de observação direta das atividades do ateliê. A entrevista levantou as práticas de cadastro de peças, estoque, vendas, clientes, encomendas, faturamento e formação de preço. A observação se concentrou na produção, na organização e consulta de peças, no atendimento, nas vendas, nas anotações financeiras e na conferência do estoque.

Com o sistema finalizado, realizamos também uma validação com a proprietária, focada no uso do sistema.

### 2.2 Requisitos de negócio

- **RN01 — Organização:** reduzir a dependência de anotações manuais para acompanhar produtos, estoque e pedidos.
- **RN02 — Rastreabilidade:** conservar o histórico de movimentações de estoque, vendas e cancelamentos.
- **RN03 — Acompanhamento:** facilitar a consulta de vendas, faturamento, produtos mais vendidos e encomendas pendentes.
- **RN04 — Apoio à precificação:** tornar explícito o custo dos materiais e os percentuais aplicados ao preço sugerido.

### 2.3 Requisitos de usuário

- A proprietária acessa as funções administrativas por autenticação.
- A usuária cadastra e consulta peças e insumos e corrige seus saldos com rastreabilidade.
- A usuária registra vendas e encomendas e acompanha seus estados.
- A proprietária consulta relatórios e configura os dados de operação sem precisar interagir diretamente com o banco.
- Os clientes do ateliê são registros do sistema; não possuem conta nem acesso à aplicação.

### 2.4 Incluído no escopo

Autenticação; catálogo e categorias; estoque de peças e insumos; movimentações; vendas, pagamentos, descontos, cancelamentos e comprovantes; cadastro de clientes usado nos fluxos de venda e encomenda; encomendas; painel inicial; relatórios; cálculo de preço sugerido.

### 2.5 Fora do escopo

- Loja virtual ou venda pública de peças do brechó.
- Divulgação e integração com redes sociais.
- Criação de apostilas ou e-books de receitas culinárias.
- Gestão de um futuro negócio de bordados.
- Aplicativo móvel nativo. O produto entregue é uma aplicação web acessada pelo navegador.

## 3. Requisitos funcionais e situação na versão final

A tabela abaixo apresenta a situação de cada requisito funcional no sistema final.

| ID | Requisito | Situação |
| --- | --- | --- |
| RF01 | Autenticar usuária por e-mail e senha. | Implementado. Login, JWT e autorização por perfil. |
| RF02 | Cadastrar peça com dados, estoque inicial e foto. | Implementado. A foto é salva no sistema de arquivos do backend; no Render gratuito esse armazenamento é efêmero (ver seção 3.1). |
| RF03 | Editar dados de uma peça. | Implementado. |
| RF04 | Desativar peça preservando histórico. | Implementado. O produto é marcado como inativo. |
| RF05 | Consultar peças cadastradas. | Implementado. |
| RF06 | Pesquisar e filtrar por informações da peça. | Implementado no catálogo, com os filtros expostos pela tela e pela API. |
| RF07 | Cadastrar e organizar categorias. | Implementado. |
| RF08 | Controlar estoque de peças e insumos, com unidades. | Implementado. ItemEstoque é a classe-base de Produto e Insumo; as unidades são unidade, metro e grama. |
| RF09 | Registrar entrada de peça produzida ou insumo adquirido. | Implementado. A entrada é registrada como movimentação. |
| RF10 | Corrigir saldo com ajuste justificado. | Implementado. O ajuste exige motivo e gera histórico. |
| RF11 | Sinalizar item no nível mínimo de estoque. | Implementado. Há consulta de estoque baixo e indicação no painel e na tela de estoque. |
| RF12 | Registrar venda com um ou mais produtos. | Implementado. |
| RF13 | Baixar estoque ao concluir venda. | Implementado. O backend valida a disponibilidade e registra a saída. |
| RF14 | Calcular subtotal, desconto e total. | Implementado. O desconto é um valor monetário, não um percentual. |
| RF15 | Registrar forma de pagamento. | Implementado. PIX, dinheiro, cartão e outros. |
| RF16 | Aplicar desconto em venda. | Implementado. Regras de negócio impedem total inválido. |
| RF17 | Cadastrar cliente. | Implementado nos fluxos de seleção de cliente para venda e encomenda. Não há módulo independente de clientes no menu. |
| RF18 | Consultar histórico de compras e encomendas de um cliente. | Parcial. O histórico de vendas por cliente está disponível; a consulta conjunta de compras e encomendas em uma única tela não foi implementada. |
| RF19 | Registrar encomenda associada a cliente. | Implementado. Guarda descrição, valor, datas, observações e situação; o produto é opcional no modelo atual. |
| RF20 | Acompanhar situação da encomenda. | Implementado. As situações são registrada, em produção, pronta, entregue e cancelada. |
| RF21 | Consultar histórico de vendas. | Implementado. Inclui situação e filtros da tela. |
| RF22 | Cancelar venda e devolver estoque quando aplicável. | Implementado. O cancelamento fica registrado e a saída de estoque é revertida. |
| RF23 | Exibir comprovante/resumo de venda. | Implementado. O comprovante é um resumo apresentado pela aplicação. |
| RF24 | Mostrar indicadores principais no painel. | Implementado. Vendas do dia, faturamento do mês (ADMIN), peças disponíveis, estoque baixo e encomendas pendentes. |
| RF25 | Consultar vendas em determinado período. | Implementado. Relatório restrito ao perfil ADMIN. |
| RF26 | Consultar faturamento por intervalo e agrupamento. | Implementado. Relatório restrito ao perfil ADMIN. |
| RF27 | Identificar produtos mais vendidos. | Implementado. Relatório restrito ao perfil ADMIN. |
| RF28 | Registrar histórico de entrada, saída e ajuste. | Implementado. O histórico é persistido junto aos itens de estoque. |
| RF29 | Calcular preço sugerido a partir de materiais, custos indiretos e margem. | Implementado. O cálculo é feito no backend e pode ser aplicado ao preço do produto. |

### 3.1 Limitações conhecidas

- **RF18:** é a principal diferença em relação à descrição original. O histórico de vendas por cliente existe, mas a consulta conjunta de vendas e encomendas não foi implementada na interface.
- **Fotos dos produtos:** a foto é salva em arquivo no backend e o banco guarda apenas a referência. A configuração gratuita do Render não oferece disco persistente; por isso, uma reinicialização, suspensão ou novo deploy pode remover os arquivos enviados.
- **Gestão de usuários:** existe um endpoint administrativo para criar usuários, mas o frontend não tem tela de gestão de usuários. Contas adicionais são criadas por chamada autenticada à API.
- **Desconto:** o desconto de venda é um valor em moeda. Mantemos essa regra clara na interface e nos exemplos da documentação.

## 4. Requisitos não funcionais

| ID | Requisito | Situação |
| --- | --- | --- |
| RNF01 — Usabilidade | Textos objetivos, ações identificadas, navegação simples e mensagens compreensíveis. | A interface Vue/Vuetify usa páginas e ações explícitas. A aceitação final de usabilidade depende da avaliação da cliente. |
| RNF02 — Acessibilidade visual | Texto legível, contraste e botões fáceis de identificar. | Usamos estilo visual próprio e componentes Vuetify. Não fizemos auditoria automática WCAG; por isso, não declaramos conformidade formal. |
| RNF03 — Desempenho | Operações comuns preferencialmente até 2 segundos em condições normais. | Não medimos carga nem latência; o limite é uma meta, não um resultado medido. O primeiro acesso após a suspensão do serviço no Render pode demorar mais. |
| RNF04 — Integridade | Impedir estoque negativo e manter rastreabilidade de movimentações. | As regras estão no domínio e os testes do backend cobrem saldos, vendas e movimentações. A suíte automatizada não substitui a verificação em produção. |

## 5. Histórias de usuário (3C — síntese atualizada)

As histórias abaixo preservam a intenção da Entrega 2 em formato compacto. A coluna de critério resume a confirmação esperada; a matriz de requisitos da seção 3 registra a situação de implementação.

| ID | Cartão / objetivo | Conversação e critério de confirmação |
| --- | --- | --- |
| HU01 | Acessar o sistema com credenciais. | Credenciais válidas abrem a aplicação; inválidas não autenticam; a senha fica oculta. |
| HU02 | Cadastrar uma peça. | Informar nome, categoria, tamanho, cor, preço e demais dados; após salvar, a peça aparece no catálogo. |
| HU03 | Associar foto à peça. | Selecionar imagem e vinculá-la ao produto para consulta visual. |
| HU04 | Alterar dados de uma peça. | Carregar os valores atuais, editar e persistir as mudanças. |
| HU05 | Desativar peça fora de produção. | Confirmar a ação, retirar dos itens disponíveis e preservar vendas antigas. |
| HU06 | Encontrar peça pelo nome. | A busca retorna os produtos correspondentes sem percorrer toda a lista. |
| HU07 | Filtrar peças por categoria, tamanho ou disponibilidade. | A lista acompanha os critérios e os filtros podem ser removidos. |
| HU08 | Criar categorias. | Categoria com nome válido pode ser usada no cadastro de peças. |
| HU09 | Consultar estoque de peças. | Exibir saldo e indicar itens sem disponibilidade. |
| HU10 | Registrar peças recém-produzidas. | Somar a quantidade ao estoque e registrar a entrada. |
| HU11 | Corrigir saldo de estoque. | Informar novo saldo e motivo; guardar o ajuste no histórico. |
| HU12 | Identificar estoque baixo. | Destacar itens no limite mínimo sem alterar o saldo. |
| HU13 | Cadastrar cliente para uma operação. | Informar nome e dados de contato e disponibilizar o cliente nos fluxos. |
| HU14 | Consultar histórico de cliente. | Consultar compras e encomendas relacionadas; a consulta conjunta está parcial na interface atual (ver RF18). |
| HU15 | Iniciar venda com itens. | Selecionar produtos e quantidades, associar cliente opcionalmente e revisar o total. |
| HU16 | Calcular total automaticamente. | Recalcular subtotal e total quando itens ou quantidades mudam. |
| HU17 | Aplicar desconto. | Registrar desconto monetário e recalcular o total, sem permitir valor final inválido. |
| HU18 | Informar pagamento. | Selecionar a forma aceita e exibi-la no histórico. |
| HU19 | Finalizar venda. | Verificar saldo, persistir a operação, baixar estoque e registrar movimentação. |
| HU20 | Emitir comprovante da venda. | Mostrar itens, quantidades, valores, data e forma de pagamento. |
| HU21 | Cancelar venda incorreta. | Confirmar o cancelamento, identificá-lo no histórico e devolver itens ao estoque quando aplicável. |
| HU22 | Registrar encomenda. | Associar cliente e informar descrição, valor e previsão de entrega. |
| HU23 | Atualizar etapa de encomenda. | Alterar a situação entre registrada, em produção, pronta, entregue e cancelada. |
| HU24 | Consultar encomendas pendentes. | Listar pedidos não entregues com cliente, previsão e situação. |
| HU25 | Consultar vendas anteriores. | Filtrar e abrir detalhes, identificando vendas canceladas. |
| HU26 | Consultar faturamento por período. | Somar vendas válidas e excluir cancelamentos do resultado. |
| HU27 | Identificar produtos mais vendidos. | Exibir ranking por quantidade vendida no período selecionado. |
| HU28 | Ver resumo ao entrar. | Mostrar vendas, faturamento, estoque baixo e encomendas pendentes em painel simples. |
| HU29 | Usar interface simples e legível. | Manter textos, botões, confirmações e navegação consistentes. |
| HU30 | Calcular preço sugerido. | Somar materiais, custos indiretos e margem; permitir revisar e aplicar o preço. |

## 6. Arquitetura implementada

O sistema segue a arquitetura cliente-servidor. O navegador carrega a aplicação Vue publicada como conteúdo estático. O frontend chama a API REST Java/Spring Boot por HTTPS. A API aplica autenticação e regras de negócio, acessa o PostgreSQL no Supabase via JDBC e executa as migrações com Flyway.

```mermaid
flowchart LR
  U["Proprietária ou atendente<br/>Navegador"] -->|HTTPS| V["Vercel<br/>Vue 3 + Vuetify (SPA estática)"]
  V -->|"REST/JSON + JWT<br/>CORS por domínio"| A["Render<br/>Docker + Java 21<br/>Spring Boot API"]
  A --> S["Autenticação<br/>JWT + perfis"]
  A --> D["Domínios da API<br/>Catálogo e estoque<br/>Vendas e clientes<br/>Encomendas e relatórios"]
  A -->|"JDBC/TLS<br/>Flyway"| P[("Supabase<br/>PostgreSQL")]
  A -->|"upload de fotos"| F["Filesystem do serviço<br/>Render gratuito: efêmero"]
```

### 6.1 Componentes e responsabilidades

| Componente | Responsabilidade |
| --- | --- |
| Vue 3, Vue Router e Vuetify | Interface, navegação, formulários e apresentação dos dados. |
| Serviço HTTP do frontend | Acrescenta o token de sessão e envia as requisições à API configurada em `VITE_API_BASE_URL`. |
| Java 21 e Spring Boot | API REST, validação, autenticação e autorização, regras de negócio e persistência. |
| Spring Security e JWT | Controle de sessão e restrição das operações administrativas. Relatórios e gestão de usuários exigem ADMIN. |
| Spring Data JPA | Mapeamento das entidades e operações de persistência. |
| Flyway | Versionamento e aplicação das alterações no esquema PostgreSQL. |
| Supabase PostgreSQL | Armazenamento de usuários, produtos, insumos, estoque, clientes, vendas, encomendas e histórico. |
| Render | Build e execução da API em contêiner Docker. |
| Vercel | Build e publicação da SPA do frontend. |

### 6.2 Modelo de domínio atualizado

O diagrama conceitual da Entrega 2 continua útil para explicar o domínio, com duas diferenças em relação ao código final: valores e saldos usam `BigDecimal`, e o estado da venda inclui `EM_ABERTO`. A relação de cliente com venda é opcional; a encomenda exige cliente e pode referenciar um produto.

```mermaid
classDiagram
  class Usuario {
    nome
    email
    senhaHash
    perfil
    ativo
  }
  class ItemEstoque {
    id
    nome
    quantidade
    unidadeMedida
    estoqueMinimo
  }
  class Produto {
    categoria
    tamanho
    cor
    preco
    descricao
    foto
    ativo
  }
  class Insumo {
    custoUnitario
  }
  class Categoria {
    nome
  }
  class MovimentacaoEstoque {
    tipo
    quantidade
    data
    motivo
  }
  class Cliente {
    nome
    telefone
    observacoes
  }
  class Venda {
    clienteId opcional
    situacao
    desconto
    formaPagamento
    criadaEm
    concluidaEm
    canceladaEm
  }
  class ItemVenda {
    produtoId
    quantidade
    precoUnitario
  }
  class Encomenda {
    descricao
    valor
    dataPedido
    previsaoEntrega
    situacao
  }
  class EncomendaInsumo {
    insumo
    quantidade
  }
  class ComposicaoPreco {
    percentualCustosIndiretos
    margemLucro
    precoAjustado
  }
  class ItemComposicao {
    insumo
    quantidadeUsada
  }
  ItemEstoque <|-- Produto
  ItemEstoque <|-- Insumo
  Categoria "1" --> "0..*" Produto
  ItemEstoque "1" --> "0..*" MovimentacaoEstoque
  Cliente "0..1" --> "0..*" Venda
  Venda "1" --> "1..*" ItemVenda
  ItemVenda "0..*" --> "1" Produto
  Cliente "1" --> "0..*" Encomenda
  Encomenda "0..*" --> "0..1" Produto
  Encomenda "1" --> "0..*" EncomendaInsumo
  EncomendaInsumo "0..*" --> "1" Insumo
  Produto "1" --> "0..*" ComposicaoPreco
  ComposicaoPreco "1" --> "1..*" ItemComposicao
  ItemComposicao "0..*" --> "1" Insumo
```

### 6.3 Fluxo principal: concluir uma venda

```mermaid
sequenceDiagram
  actor U as Usuária
  participant F as Frontend Vue
  participant A as API Spring Boot
  participant B as Supabase PostgreSQL
  U->>F: Seleciona cliente opcional, produtos e quantidades
  F->>A: POST /api/vendas/completa (JWT)
  A->>A: Valida itens, preço, desconto e pagamento
  A->>B: Persiste venda e itens
  A->>B: Registra saídas de estoque e movimentações
  A-->>F: Venda concluída e dados do comprovante
  F-->>U: Exibe resumo da venda
```

### 6.4 Diagramas da Entrega 2

Os diagramas de atividade RF01–RF29 e o diagrama de classes da Entrega 2 estão em `Documentos/Diagramas`. Eles foram elaborados antes da conclusão do backend; por isso, nomes e estados podem diferir do código final. Para esta versão, os diagramas das seções 6.2 e 6.3 são a referência.

## 7. Tecnologias utilizadas

| Tecnologia | Onde é usada |
| --- | --- |
| Java 21 | Linguagem do backend. |
| Spring Boot 4 | Inicialização da API e integração dos módulos web, segurança, JPA, validação e Actuator. |
| Spring Security + JWT | Autenticação e autorização baseada em perfil. |
| Spring Data JPA / Hibernate | Persistência das entidades. |
| Flyway | Migrações versionadas do banco. |
| PostgreSQL | Banco relacional hospedado no Supabase. |
| Vue 3 | Interface web reativa. |
| Vue Router | Rotas da aplicação e proteção de telas. |
| Vuetify | Componentes visuais. |
| Vite | Desenvolvimento e build do frontend. |
| Maven | Dependências, build e execução dos testes do backend. |
| JUnit 5, Spring Test, H2 e Testcontainers | Testes unitários, de integração e de persistência. |
| Vitest, Vue Test Utils e jsdom | Testes unitários e de componentes do frontend Vue. |
| Docker | Empacotamento da API para o Render; a imagem usa Maven/Temurin 21 para o build e Temurin JRE 21 para a execução. |
| GitHub Actions | Automação dos testes do backend, build do frontend e workflows auxiliares de backup e keep-alive. |
| Render / Vercel / Supabase | Hospedagem da API / do frontend / do PostgreSQL, respectivamente. |

## 8. Testes e integração contínua

### 8.1 Testes no backend

O backend possui testes JUnit para regras de negócio, entidades, repositórios, segurança, JWT, validações, vendas, encomendas, estoque, relatórios, CORS e migrações. Os testes de integração (arquivos `*IT`) usam Spring Boot, MockMvc e PostgreSQL real via Testcontainers; os testes unitários e de repositório também usam H2 em modo PostgreSQL onde configurado.

O workflow `backend-tests.yml` é disparado em push e pull request que alterem `Backend/**` ou o próprio workflow, e executa:

```bash
cd Backend
mvn -B -ntp verify
```

O `verify` inclui as fases de teste unitário e de integração configuradas pelo Maven Failsafe. As integrações com Testcontainers exigem Docker disponível no ambiente, o que o runner do GitHub Actions oferece. O `Backend/Dockerfile` usa `-DskipTests` para montar a imagem de produção; portanto, os testes ficam a cargo do workflow de CI, não do build do contêiner.

### 8.2 Frontend

O frontend utiliza Vitest como executor, Vue Test Utils para montar componentes e jsdom para simular o navegador. A suíte verifica formatação de valores e datas, conversão de números, armazenamento e encerramento de sessão, cabeçalhos e erros HTTP, upload de fotos, validação e autenticação na tela de login e o fluxo de nova venda, incluindo limite de estoque, cálculo do subtotal e envio dos dados à API.

O workflow `frontend-build.yml` instala as dependências com `npm ci`, executa `npm test` e, se os testes passarem, executa `npm run build`.

Comandos reproduzíveis de teste e build:

```bash
cd Frontend
npm ci
npm test
npm run build
```

### 8.3 Cobertura e resultados

O projeto ainda não tem medição percentual de cobertura configurada (por exemplo, JaCoCo para o backend), e por isso não declara percentual de cobertura. A quantidade de arquivos de teste, por si só, não comprova cobertura.

Execução local em 01/12/2026: os testes do frontend concluíram com **23 testes aprovados em 5 arquivos**, e `npm run build` concluiu com sucesso. No backend, `mvn -B -ntp test` concluiu com **138 testes, 0 falhas, 0 erros e 0 ignorados**. A fase completa `mvn -B -ntp verify`, que inclui testes de integração com Testcontainers, depende de Docker e não foi executada neste ambiente porque Docker não está instalado; o workflow do GitHub Actions executa essa fase em runner com Docker.

Na consulta realizada em 01/12/2026, `npm audit` reportou quatro vulnerabilidades moderadas em dependências transitivas de desenvolvimento utilizadas pelo Vue Test Utils; não foram reportadas vulnerabilidades altas ou críticas. Essas dependências não fazem parte do bundle de produção e devem ser atualizadas quando houver versões compatíveis corrigidas.

### 8.4 Relação entre testes e deploy

- Um push ou PR com mudanças no backend dispara o workflow Maven; mudanças no frontend disparam os testes Vitest e o build.
- Render e Vercel executam seus próprios comandos de build e deploy ao receber alterações na branch conectada. Esses builds não equivalem à suíte completa de testes.
- Após publicar, fazemos uma validação funcional separada no endereço público (seção 10): abrir o frontend, autenticar e percorrer operações representativas.
- O health check do Render em `/actuator/health` verifica a disponibilidade da API e do banco, mas não testa todos os requisitos funcionais.

## 9. Deploy e operação

### 9.1 Topologia publicada

- **Frontend:** Vercel, raiz do projeto `Frontend`, build `npm run build`, saída `dist`.
- **API:** Render Web Service com runtime Docker, raiz `Backend`, `Backend/Dockerfile`, porta fornecida por `PORT` e health check em `/actuator/health`.
- **Banco:** PostgreSQL gerenciado no Supabase, acessado pelo backend via JDBC/SSL, com credenciais mantidas como variáveis privadas do serviço.
- **Integração:** o frontend define `VITE_API_BASE_URL` com a URL pública da API, e a API autoriza a origem do frontend por `CORS_ALLOWED_ORIGINS`.

### 9.2 Endereços

- API Render: https://gestao-atelie-brcs.onrender.com
- Health check: https://gestao-atelie-brcs.onrender.com/actuator/health
- Frontend: https://gestao-atelie-orpin.vercel.app

### 9.3 Segredos e migrações

As credenciais do banco, o `JWT_SECRET`, o usuário e a senha administrativos e as demais chaves existem apenas em variáveis protegidas do Render e do GitHub Actions. Elas não aparecem neste documento, no código nem em variáveis `VITE_*`. O Flyway aplica as migrações ao iniciar a aplicação, e o histórico de versões fica no próprio banco.

### 9.4 Limites dos planos gratuitos

- **Render:** suspende serviços web gratuitos após 15 minutos sem tráfego, e o próximo acesso pode levar cerca de um minuto para aquecer. O filesystem é efêmero, então fotos enviadas podem desaparecer após suspensão, reinício ou novo deploy. Ver os [limites do Render Free](https://render.com/docs/free).
- **Supabase:** projetos gratuitos com pouca atividade podem ser pausados após uma semana. O repositório tem um workflow de keep-alive, mas sua eficácia depende do secret `SUPABASE_DB_URL` e da execução bem-sucedida do workflow; ele não garante disponibilidade. Ver a [política de pausa do Supabase](https://supabase.com/docs/guides/platform/billing-on-supabase).
- **Backup:** há um workflow de dump para o Cloudflare R2 que só executa se as credenciais exigidas estiverem configuradas. Testar a restauração a partir do dump faz parte dos próximos passos.
- **Vercel:** o plano Hobby limita o uso a projetos pessoais e não comerciais. A publicação atual atende a uma demonstração acadêmica; para a operação comercial do ateliê, será preciso escolher um plano ou host autorizado para esse uso. Ver as [condições do Vercel Hobby](https://vercel.com/docs/plans/hobby).

## 10. Validação da aplicação publicada

O sistema final foi validado pela equipe no endereço público, com dados fictícios ou de apresentação e sem exposição de informações pessoais da cliente.

| Passo | Verificação | Resultado |
| --- | --- | --- |
| 1 | Abrir o domínio da Vercel e confirmar o carregamento da tela de login. | Validado pela equipe. |
| 2 | Fazer login com conta de demonstração e confirmar a navegação protegida. | Validado pela equipe. |
| 3 | Consultar catálogo e estoque e confirmar os dados retornados pela API. | Validado pela equipe. |
| 4 | Criar e concluir uma venda de demonstração e verificar a baixa no estoque e o comprovante. | Validado pela equipe. |
| 5 | Criar e atualizar uma encomenda de demonstração e verificar sua situação. | Validado pela equipe. |
| 6 | Conferir painel e relatórios com dados de demonstração e perfil ADMIN. | Validado pela equipe. |
| 7 | Abrir `/actuator/health` e registrar o estado do serviço. | Validado pela equipe. |
| 8 | Confirmar que o domínio da Vercel está em `CORS_ALLOWED_ORIGINS` no Render e que as chamadas ocorrem sem erro de CORS. | Validado pela equipe. |

## 11. Conclusões e próximos passos

O sistema implementa os principais módulos previstos na Entrega 2 e está organizado em frontend web, API REST e banco PostgreSQL. O backend cobre os requisitos funcionais de forma ampla, com workflows de teste e build separados para backend e frontend.

As limitações que permanecem são: o histórico consolidado de compras e encomendas por cliente (RF18), a falta de medição de cobertura e de desempenho, e as restrições dos planos gratuitos de hospedagem.

### Próximos passos

- Decidir se o RF18 será implementado ou mantido como limitação conhecida.
- Configurar a medição de cobertura do backend e ampliar a cobertura dos testes automatizados.
- Migrar o upload de fotos para armazenamento persistente, como o Supabase Storage.
- Confirmar os secrets dos workflows de backup e keep-alive e testar a restauração de um backup.
- Avaliar planos de hospedagem adequados à operação comercial do ateliê.

## 12. Referências e artefatos

- Especificação de Requisitos — Entrega 1.
- Entrega 2 — diagramas e arquitetura planejada.
- Feedback da Validação do Protótipo.
- Diagramas de atividade RF01–RF29.
- Diagrama de classes em Mermaid.
- README e repositório do projeto.
- Workflows de testes do backend e de build do frontend.
- Workflows de backup e keep-alive.
