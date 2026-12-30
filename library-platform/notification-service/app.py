import json
import logging
import os
import time

import ecs_logging
from kafka import KafkaConsumer

handler = logging.StreamHandler()
handler.setFormatter(ecs_logging.StdlibFormatter(extra={'service.name': 'notification-service'}))
logging.basicConfig(level=logging.INFO, handlers=[handler])
log = logging.getLogger('notification-service')
logging.getLogger('kafka').setLevel(logging.WARNING)  # keep the library's chatter out

bootstrap = os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'kafka:9092')
topic = os.getenv('KAFKA_TOPIC', 'library.loan-created')
group_id = os.getenv('KAFKA_GROUP_ID', 'notification-service')

log.info(f"Notification service starting. bootstrap={bootstrap} topic={topic} group={group_id}")

# retry loop so it waits for Kafka to be ready
while True:
    try:
        consumer = KafkaConsumer(
            topic,
            bootstrap_servers=bootstrap,
            group_id=group_id,
            auto_offset_reset='earliest',
            value_deserializer=lambda v: v.decode('utf-8')
        )
        log.info("Connected to Kafka. Waiting for events...")
        for message in consumer:
            headers = dict(message.headers or [])
            raw_id = headers.get('X-Correlation-Id')
            context = {'correlationId': raw_id.decode('utf-8', 'replace')} if raw_id else {}
            try:
                event = json.loads(message.value)
                # Only these fields are logged, never the whole event.
                log.info(f"Received event_id={event.get('event_id')}, event_type={event.get('event_type')}, "
                         f"loan_id={event.get('data', {}).get('loan_id')}", extra=context)
            except Exception:
                log.warning(f"Received non-JSON message of length {len(message.value)}", extra=context)
    except Exception as e:
        log.warning(f"Kafka not ready yet: {e}. Retrying in 5 seconds...")
        time.sleep(5)
