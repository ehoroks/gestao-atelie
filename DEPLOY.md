# Deploy de demonstração: Render + Vercel + Supabase

## Antes de publicar

1. Integrar `feature/front-end` em `main` por um PR revisado.
2. Confirmar no Supabase que a migration `V206` está com `success = true` em
   `flyway_schema_history`. Se ainda não estiver, siga a observação sobre
   `SPRING_FLYWAY_OUT_OF_ORDER` durante a primeira inicialização abaixo.
3. O frontend do Vercel deve ser usado como demonstração acadêmica. O plano
   Hobby do Vercel é limitado a uso pessoal e não comercial.

## API no Render

1. No Render, crie um Blueprint a partir do repositório e selecione `render.yaml`
   na branch `main`.
2. Informe os valores solicitados para `DB_JDBC_URL`, `DB_USERNAME` e
   `DB_PASSWORD` usando o Session Pooler JDBC do Supabase e `sslmode=require`.
3. Gere um `JWT_SECRET` aleatório com pelo menos 32 caracteres (64 é recomendado).
   O Blueprint gera um valor automaticamente.
4. Informe `ADMIN_EMAIL` e `ADMIN_SENHA` para o bootstrap inicial. Se o usuário
   já existir no banco, o bootstrap é idempotente e não troca a senha existente.
5. Depois que o serviço for criado, copie a URL pública do Render. O health check
   configurado é `/actuator/health`.

O Render injeta a variável `PORT`; a aplicação a utiliza e continua usando `8080`
localmente.

### Migration V206 fora de ordem

Se o Render falhar com `Detected resolved migration not applied to database: 206`,
adicione temporariamente `SPRING_FLYWAY_OUT_OF_ORDER=true` nas variáveis do serviço
e faça um novo deploy. Depois que `V206` aparecer com `success = true` no histórico
do Flyway, remova essa variável e faça outro deploy.

## Frontend no Vercel

1. Importe o mesmo repositório no Vercel e defina o Root Directory como `Frontend`.
2. Defina `VITE_API_BASE_URL` como a URL pública do Render, sem barra no final,
   por exemplo `https://cirinha-atelie-api.onrender.com`.
3. Faça o deploy e copie o domínio HTTPS gerado pelo Vercel.
4. No Render, atualize `CORS_ALLOWED_ORIGINS` para esse domínio exato, por
   exemplo `https://cirinha-atelie.vercel.app`, e faça redeploy da API.
5. Teste login, catálogo, vendas, encomendas e relatórios no domínio do Vercel.

## Limites do plano gratuito neste projeto

- O serviço gratuito do Render suspende após 15 minutos sem tráfego e pode levar
  cerca de um minuto para responder à primeira requisição depois disso.
- O sistema salva fotos no disco local do backend. O disco gratuito do Render é
  efêmero; fotos enviadas podem desaparecer em reinícios, suspensões ou deploys.
  Para preservar fotos, é necessária uma integração com armazenamento persistente,
  como Supabase Storage.
- Projetos gratuitos do Supabase podem pausar após uma semana com pouca atividade.
  O workflow de keep-alive existente ajuda, mas não garante disponibilidade
  contínua; confira periodicamente o histórico de Actions e o painel do Supabase.
- O plano Hobby do Vercel restringe o uso a projetos pessoais e não comerciais.
  Se o sistema for usado na operação comercial do ateliê, escolha um plano ou
  hospedagem cujos termos permitam esse uso.

Não coloque credenciais em arquivos versionados ou em variáveis `VITE_*`.
