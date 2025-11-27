This is the Wallet Service
It runs on port 9000
It requires Java 21 and docker to run.

A docker compose file is provided in the root directory to instantiate a mysql instance.

This system implements the double entry accounting system. Where by each transaction is recorded in two accounts.
To achieve double entry, any deposit or withdrawal to a particular account is accompanied by counter transaction in a prebuild wallet **CASH**

All transactions are recorded as journals called TranHeader.
Each tran header has at least 2 PartTrans which is basically a journal line entry.
Each transaction must be verified to take effect; however, the system simple calls the `createAndVerify` method to perform both at the same time.

There are 2 types of Wallets. `OFFICE` and `CUSTOMER`.
- Office wallets allow for overdrafts, that is why a transaction will still happen on cash wallet even if the wallet balance is less.
- Customer wallets are not allowed to overdraw.
- This is inspired by most financial systems where office accounts hold virtual money.

Only unit tests are implemented. With a 90% coverage. Only core functionalities are tested. Controllers are not.

## Design considerations
This is a straight forward app whose functionalities are highly dependent on one another.
There was no need to split it into microservices as that would increase complexity without reaping any benefits.

## API Documentation
Swagger documentation is available at `/swagger-ui.html`