# Minhas Finanças – Aplicativo de Finanças Pessoais (Android / Java)

Trabalho Final – Desenvolvimento para Dispositivos Móveis (Prof. Clênio Silva)

## Como abrir e rodar

1. Abra o **Android Studio** → **File › Open** → selecione a pasta `FinancasPessoais`.
2. Aguarde o **Gradle Sync** terminar (precisa de internet na primeira vez; ele baixa o Gradle 8.9 e as bibliotecas).
   - Se aparecer o aviso de atualizar o *Android Gradle Plugin*, pode aceitar ou ignorar; as duas opções funcionam.
   - Se pedir para instalar o **SDK 35**, clique no link **Install** que aparece.
3. Crie/escolha um emulador (Device Manager) ou conecte o celular com a depuração USB ativada.
4. Clique em **Run ▶**.
5. No app, abra o menu (⋮) → **Gerar dados de exemplo** para popular 6 meses de transações e ver os gráficos.

Requisitos: Android 7.0 (API 24) ou superior.

## Funcionalidades

| Requisito do trabalho | Onde está no app |
|---|---|
| Desenvolvimento Android em Java | 5 Activities, adapters, views customizadas |
| CRUD com SQLite | `DatabaseHelper`, `TransactionDao`, `CategoryDao` (transações e categorias) |
| Integração com API externa | Tela **Cotações**: AwesomeAPI (dólar, euro, libra, bitcoin) + conversor |
| Material Design | Tema Material 3, cards, chips, FAB, TextInputLayout, diálogos, Snackbar |
| Navegação entre telas | Principal → Formulário / Relatórios / Categorias / Cotações |
| Persistência de dados | Banco SQLite local (`financas.db`) |
| Tratamento de erros | try/catch em todas as operações de banco e rede, mensagens amigáveis, botão "Tentar novamente" |
| Validação de entrada | Descrição, valor (formato, zero, limite), categoria e data obrigatórios; nome de categoria duplicado |
| Gráficos e relatórios | Rosca de despesas por categoria + barras dos últimos 6 meses + compartilhar relatório |

Outros detalhes: busca por descrição/categoria, filtro Receitas/Despesas, navegação entre meses,
saldo acumulado, "Desfazer" ao excluir, regra que impede excluir categoria com transações (chave estrangeira).

## Estrutura do código

```
app/src/main/java/com/example/financaspessoais/
├── data/          DatabaseHelper (SQLite), TransactionDao, CategoryDao, SampleDataGenerator
├── model/         Transaction, Category, CategoryTotal, MonthTotal, Quote
├── network/       QuoteService (HttpURLConnection + thread em segundo plano + JSON)
├── ui/            MainActivity, TransactionFormActivity, ReportActivity, CategoriesActivity, QuotesActivity
│   ├── adapters/  TransactionAdapter, CategoryAdapter (RecyclerView)
│   └── charts/    PieChartView, BarChartView (desenhados com Canvas)
└── util/          Formatters, MonthRef, Palette, ViewUtils
```

Banco de dados:

- `categorias` (id, nome, tipo, cor) – UNIQUE(nome, tipo)
- `transacoes` (id, descricao, valor_centavos, tipo, categoria_id → categorias.id, data, observacao)

Os valores são guardados em **centavos** (inteiro) para evitar erros de arredondamento.

## Roteiro sugerido para a apresentação (~5 min)

1. **Abertura (30 s)** – "Fizemos um app de finanças pessoais em Java, com SQLite, Material Design e API de cotações."
2. **Tela principal** – mostre o cartão de saldo, receitas e despesas do mês; troque de mês com as setas.
3. **Create** – toque em **Nova transação**, tente salvar vazio (mostre as **validações**), depois preencha
   e salve. Mostre que o saldo atualizou.
4. **Update** – toque na transação, altere o valor e salve.
5. **Delete** – pressione e segure uma transação → Excluir → mostre o **Desfazer**.
6. **Busca e filtros** – use a lupa e os chips Receitas/Despesas.
7. **Gerar dados de exemplo** (menu ⋮) → abra **Relatórios**: gráfico de rosca, barras de 6 meses e
   **Compartilhar**.
8. **Categorias** – crie uma categoria nova com cor; tente excluir uma categoria em uso e mostre o bloqueio.
9. **Cotações** – mostre a API em tempo real e o conversor. (Opcional: ligue o modo avião e mostre a
   mensagem de erro + "Tentar novamente".)
10. **Código** – mostre rapidamente `DatabaseHelper` (CREATE TABLE), `TransactionDao` (consultas SQL) e
    `QuoteService` (chamada HTTP em thread separada).
