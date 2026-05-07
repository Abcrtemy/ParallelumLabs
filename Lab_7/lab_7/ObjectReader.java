package org.example.lab_7;

import io.mappedbus.MappedBusReader;
import io.mappedbus.MappedBusMessage;

public class ObjectReader {

    public static void main(String[] args) throws Exception {
        MappedBusReader reader = new MappedBusReader("/tmp/test-message", 2000000L, 12);
        reader.open();

        PriceUpdate priceUpdate = new PriceUpdate();
        MappedBusMessage message;

        System.out.println("Reader started, waiting for messages...");

        while (true) {
            if (reader.next()) {
                boolean recovered = reader.hasRecovered();
                int type = reader.readType();
                switch (type) {
                    case PriceUpdate.TYPE:
                        message = priceUpdate;
                        break;
                    default:
                        throw new RuntimeException("Unknown type: " + type);
                }
                reader.readMessage(message);
                System.out.println("Read: " + message + ", hasRecovered=" + recovered);
            }
        }
    }
}