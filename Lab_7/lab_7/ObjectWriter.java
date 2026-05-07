package org.example.lab_7;

import io.mappedbus.MappedBusWriter;

public class ObjectWriter {

    public static void main(String[] args) throws Exception {
        int source = args.length > 0 ? Integer.parseInt(args[0]) : 1;

        MappedBusWriter writer = new MappedBusWriter("/tmp/test-message", 2000000L, 12);
        writer.open();

        PriceUpdate priceUpdate = new PriceUpdate();

        System.out.println("Writer started (source=" + source + "), sending 1000 messages...");

        for (int i = 0; i < 1000; i++) {
            priceUpdate.setSource(source);
            priceUpdate.setPrice(i * 2);
            priceUpdate.setQuantity(i * 4);
            writer.write(priceUpdate);
            Thread.sleep(1000);
        }

        System.out.println("Writer done.");
    }
}