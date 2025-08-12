#!/bin/bash

FROM_ID=3
TO_ID=4
AMOUNT="10.00"
CURRENCY="USD"
URL="http://localhost:8080/api/transfer"
CONCURRENT_REQUESTS=10

echo "Starting $CONCURRENT_REQUESTS concurrent transfers from account $FROM_ID to $TO_ID"

for i in $(seq 1 $CONCURRENT_REQUESTS)
do
  curl -s -X POST $URL \
    -H "Content-Type: application/json" \
    -d "{\"fromId\":$FROM_ID,\"toId\":$TO_ID,\"amount\":\"$AMOUNT\",\"targetCurrency\":\"$CURRENCY\"}" \
    &  # run in background
done

wait
echo "All $CONCURRENT_REQUESTS requests completed."
echo "Concurrent transfers simulation completed."
echo "You can check the account balances to verify the transfers."