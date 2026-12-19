import json
import os
import time
from kafka import KafkaConsumer

bootstrap = os.getenv('KAFKA_BOOTSTRAP_SERVERS', 'kafka:9092')
topic = os.getenv('KAFKA_TOPIC', 'library.loan-created')
group_id = os.getenv('KAFKA_GROUP_ID', 'notification-service')

print(f"Notification service starting. bootstrap={bootstrap} topic={topic} group={group_id}", flush=True)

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
        print("Connected to Kafka. Waiting for events...", flush=True)
        for message in consumer:
            try:
                event = json.loads(message.value)
                event_id = event.get('event_id')
                event_type = event.get('event_type')
                data = event.get('data', {})
                print(f"Received event_id={event_id}, event_type={event_type}, data={data}", flush=True)
            except Exception:
                print(f"Received non-JSON message: {message.value}", flush=True)
    except Exception as e:
        print(f"Kafka not ready yet: {e}. Retrying in 5 seconds...", flush=True)
        time.sleep(5)
