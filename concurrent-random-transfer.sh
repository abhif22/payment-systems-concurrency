#!/bin/bash

ACCOUNT1=3
ACCOUNT2=4
AMOUNT="2.00"
CURRENCY="USD"
TRANSFER_URL="http://localhost:8080/api/transfer"
BALANCE_URL="http://localhost:8080/api/accounts"
TOTAL_REQUESTS=200
BALANCE_CHECKS=10

echo "Starting $TOTAL_REQUESTS concurrent requests with $BALANCE_CHECKS randomly distributed balance checks"

# Create an array with 10 "balance" and 190 "transfer"
requests=()

for ((i=0; i < BALANCE_CHECKS; i++)); do
  requests+=("balance")
done

for ((i=0; i < TOTAL_REQUESTS - BALANCE_CHECKS; i++)); do
  requests+=("transfer")
done

# Shuffle array (Fisher-Yates shuffle)
for ((i=TOTAL_REQUESTS-1; i>0; i--)); do
  j=$(( RANDOM % (i+1) ))
  tmp=${requests[i]}
  requests[i]=${requests[j]}
  requests[j]=$tmp
done

# Run all requests concurrently
for reqType in "${requests[@]}"
do
  if [[ "$reqType" == "balance" ]]; then
    # Randomly pick account 3 or 4
    if (( RANDOM % 2 )); then
      ACCOUNT_ID=$ACCOUNT1
    else
      ACCOUNT_ID=$ACCOUNT2
    fi

    curl -s "$BALANCE_URL/$ACCOUNT_ID/balance" &
  else
    # Transfer request: randomly choose from/to accounts
    if (( RANDOM % 2 )); then
      FROM_ID=$ACCOUNT1
      TO_ID=$ACCOUNT2
    else
      FROM_ID=$ACCOUNT2
      TO_ID=$ACCOUNT1
    fi

    curl -s -X POST $TRANSFER_URL \
      -H "Content-Type: application/json" \
      -d "{\"fromId\":$FROM_ID,\"toId\":$TO_ID,\"amount\":\"$AMOUNT\",\"targetCurrency\":\"$CURRENCY\"}" &
  fi
done

wait
echo "All $TOTAL_REQUESTS concurrent requests completed."
