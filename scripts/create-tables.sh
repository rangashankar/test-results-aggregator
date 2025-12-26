#!/usr/bin/env bash
set -euo pipefail

REGION=${AWS_REGION:-us-east-1}
ENDPOINT=${DDB_ENDPOINT:-}

if [[ -n "${ENDPOINT}" ]]; then
  ENDPOINT_ARG="--endpoint-url ${ENDPOINT}"
else
  ENDPOINT_ARG=""
fi

aws ${ENDPOINT_ARG} dynamodb create-table \
  --region "${REGION}" \
  --table-name test_runs \
  --attribute-definitions \
      AttributeName=idempotencyKey,AttributeType=S \
      AttributeName=runIdGsi,AttributeType=S \
      AttributeName=envStage,AttributeType=S \
      AttributeName=runAt,AttributeType=S \
  --key-schema AttributeName=idempotencyKey,KeyType=HASH \
  --global-secondary-indexes \
      "IndexName=gsi_run_id,KeySchema=[{AttributeName=runIdGsi,KeyType=HASH}],Projection={ProjectionType=ALL}" \
      "IndexName=gsi_env_stage,KeySchema=[{AttributeName=envStage,KeyType=HASH},{AttributeName=runAt,KeyType=RANGE}],Projection={ProjectionType=ALL}" \
  --billing-mode PAY_PER_REQUEST

aws ${ENDPOINT_ARG} dynamodb create-table \
  --region "${REGION}" \
  --table-name test_results \
  --attribute-definitions \
      AttributeName=runId,AttributeType=S \
      AttributeName=testCaseFingerprint,AttributeType=S \
      AttributeName=testCaseFingerprintGsi,AttributeType=S \
      AttributeName=runAt,AttributeType=S \
      AttributeName=envStage,AttributeType=S \
      AttributeName=runAtEnv,AttributeType=S \
  --key-schema AttributeName=runId,KeyType=HASH AttributeName=testCaseFingerprint,KeyType=RANGE \
  --global-secondary-indexes \
      "IndexName=gsi_test_case,KeySchema=[{AttributeName=testCaseFingerprintGsi,KeyType=HASH},{AttributeName=runAt,KeyType=RANGE}],Projection={ProjectionType=ALL}" \
      "IndexName=gsi_env_stage,KeySchema=[{AttributeName=envStage,KeyType=HASH},{AttributeName=runAtEnv,KeyType=RANGE}],Projection={ProjectionType=ALL}" \
  --billing-mode PAY_PER_REQUEST

aws ${ENDPOINT_ARG} dynamodb create-table \
  --region "${REGION}" \
  --table-name test_aggregates \
  --attribute-definitions \
      AttributeName=aggKey,AttributeType=S \
      AttributeName=dimension,AttributeType=S \
      AttributeName=entityPeriod,AttributeType=S \
      AttributeName=periodKey,AttributeType=S \
  --key-schema AttributeName=aggKey,KeyType=HASH AttributeName=dimension,KeyType=RANGE \
  --global-secondary-indexes \
      "IndexName=gsi_entity_period,KeySchema=[{AttributeName=entityPeriod,KeyType=HASH},{AttributeName=periodKey,KeyType=RANGE}],Projection={ProjectionType=ALL}" \
  --billing-mode PAY_PER_REQUEST
