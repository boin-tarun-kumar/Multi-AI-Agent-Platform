package com.javatechie.workflow;

import dev.langchain4j.agentic.Agent;
import dev.langchain4j.service.V;

public interface OrderShippingParallelWorkflow {
    @Agent(
        name="orderShippingParallel",
        description="""
            Use this workflow when customer asks for both:

            1.Core order information such as product, order status, payment status or amount.
            
            AND

            2.Shipping information such as carrier, tracking number, shipment location or estimated delivery.

            This workflow retrieves order and shipment information in parallel
            """,
        outputKey="orderShippingDetails"
    )
    String getDetails(@V("request") String request);
}
