# TripSplit

TripSplit is an Android app for tracking shared trip expenses and calculating who owes whom.

## Requirements

- Add and remove trip participants. A participant who is part of an expense cannot be removed until that expense is deleted.
- Add expenses with a title, amount, payer, and the participants sharing the cost.
- Show the total spent, expense list, and a settlement plan that minimizes the number of transfers.
- Support Russian rubles (RUB), euros (EUR), US dollars (USD), and Chinese yuan (CNY).
- When changing currency while expenses exist, let the user either keep the numeric amounts and change only the currency label, or convert all expense amounts using a user-entered rate. The rate is entered as `1 current currency = X new currency`; converted amounts are rounded to the nearest minor unit.
- Update displayed totals, expenses, and settlements to use the selected currency.
- Validate expense amounts and exchange rates before accepting them.

## Current limitations

- Trip data is kept in memory and is lost when the app process is recreated or the app is closed.
- Exchange rates are entered manually; the app does not fetch rates from an external service.

## Development

The app is built with Kotlin and Jetpack Compose. Run unit tests with:

```powershell
.\gradlew.bat testDebugUnitTest
```
