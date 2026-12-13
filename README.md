# Transaction Explainer

Takes a decoded ISO 8583 transaction (as JSON) and returns a structured explanation as a typed Java record.
Built with Spring Boot, Spring AI and a **local** Llama model (Ollama), so transaction data stays on your machine.

## How it works

1. **Decode in code** (`TransactionDecoder`, `IsoReference`): status, amount, transaction type, reason and
   field meanings come from lookup tables, so they are never guessed by the model.
2. **Mask** the card number (`PanMasker`): only first 6 and last 4 digits are ever used.
3. **Narrate with the LLM** (`TransactionService`): the model writes only `summary` and `recommendedAction`,
   mapped with `.entity(...)`.
4. The result is a `TransactionExplanation` record.

## Run

```bash
ollama pull llama3.2
./mvnw spring-boot:run
```

## Endpoints

| Method | Path | Description |
|---|---|---|
| POST | `/api/explain` | Explain a transaction sent as JSON |
| GET | `/api/samples` | List the 5 sample transactions |
| GET | `/api/samples/{name}/explain` | Explain a sample |

Samples: `approved-purchase`, `insufficient-funds`, `do-not-honor`, `atm-withdrawal`, `reversal`.

```bash
curl -X POST localhost:8080/api/explain -H "Content-Type: application/json" -d '{
  "mti":"0210","pan":"4111111111111111","processingCode":"000000","amount":"000000050000",
  "currency":"356","stan":"123456","merchantName":"Reliance Fresh Mumbai","responseCode":"51"}'
```

Example response:

```json
{
  "summary": "A purchase of INR 500.00 at Reliance Fresh Mumbai was declined because of insufficient funds.",
  "transactionType": "Purchase",
  "amount": "INR 500.00",
  "status": "DECLINED",
  "reason": "Response code 51: Insufficient funds",
  "fields": [{"field": "DE 39 = 51", "meaning": "Response code: Insufficient funds"}],
  "recommendedAction": "Ask the customer to use another payment method."
}
```

## Test

```bash
./mvnw test
```

The tests cover decoding and masking and do not need Ollama. All sample data is fictional.

## Project structure

```
transaction/
  controller/  TransactionController            REST endpoints
  service/     TransactionService               interface
               TransactionValidator, TransactionDecoder
  service/impl TransactionServiceImpl           validate -> decode -> narrate with LLM
  repository/  SampleRepository                 interface
  repository/impl InMemorySampleRepository      the 5 sample transactions
  model/       TransactionRequest, TransactionExplanation, FieldMeaning,
               TransactionStatus, DecodedTransaction, Narrative
  exception/   InvalidTransactionException, SampleNotFoundException,
               ExplanationGenerationException, GlobalExceptionHandler, ErrorResponse
  config/      TransactionChatConfig            ChatClient bean + system prompt
  reference/   IsoReference                     MTI, response code, currency tables
  util/        PanMasker
```

## Errors

All errors return the same JSON shape (`timestamp`, `status`, `error`, `message`, `details`, `path`).

| Situation | HTTP |
|---|---|
| Invalid fields (bad MTI, amount, ...) | 400 |
| Missing or malformed JSON body | 400 |
| Wrong Content-Type | 415 |
| Unknown sample name | 404 |
| Ollama down or model returns unusable output | 503 |
| Anything unexpected | 500 |
