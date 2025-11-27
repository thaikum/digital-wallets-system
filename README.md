## Requirements
- Java 21
- Docker

## Major components
1. Wallet Service - the service containing the wallet logic.
2. Gateway - the gateway to the wallet service.
3. compose.yml - docker compose configuration to start mysql container for the wallet service.

## Key notes
- This system uses gradle for building and packaging.
- This system does not eureka for discovery, assumption is that most deployments are done via kubernetes which manage discovery, load balancing and scaling.
- This system implements a gateway as a proof the developer is farmiliar with microservice architecture its needs are not critical for this project.
- A monolithic approach is taken for the wallet service as splitting the functionality would be bad design as all the functionalities are highly related.

## Starting the system
- Run `docker-compose up` in the root directory.
- Use `./gradlew bootRun` inside the gateway and wallet service directories to start them.
- The gateway will be available on port 8080.
- The wallet service will be available on port 9000.
- All routes in the wallet service can be accessed via the gateway by using the prefix 'wallet-service/'
- The wallets service's APIs are documented in the swagger UI.

### Read more
For more information on the WalletService, please refer to the [WalletService README](WalletService/README.md)
