# PartPicker Pro

A desktop app (JavaFX + SQLite) for people who buy and sell second-hand PC hardware.
Track what you bought, what you listed and what you sold, and see your real profit at a glance.

## Features (MVP)

- Inventory table with add / edit / delete (double-click a row to edit)
- Search by name, condition or notes, plus category and status filters
- Sortable columns, including profit and days in stock
- Profit per part and a summary bar: money tied up in stock, revenue, realized profit
- Unsold parts older than 30 days are highlighted so you know when to lower the price
- Data stored locally in `~/.partpicker/partpicker.db`

![Partpicker Pro Interface](docs/home-page.png)

![Partpicker Pro Adding Item](docs/add-item.png)

## Tech

Java 21 · JavaFX 21 · SQLite (JDBC) · Maven · JUnit 5 · GitHub Actions

Structure:

```
com.partpicker
├── model     Part, Category, Status
├── db        Database (connection + schema), PartDao (CRUD)
├── service   ProfitCalculator, ProfitSummary
└── ui        MainView (table, filters, summary), PartDialog (add/edit form)
```

## Run

Requires JDK 21 and Maven.

```bash
mvn javafx:run      # start the app
mvn test            # run the tests
```

## Roadmap

- [ ] Build Calculator: pick parts from stock, total cost, suggested price, compatibility check
- [ ] Listing Generator: one-click ad text for marketplaces
- [ ] Monthly profit chart
- [ ] CSV export
- [ ] Native installer with `jpackage`

## License

MIT
