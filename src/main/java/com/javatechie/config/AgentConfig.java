package com.javatechie.config;

import com.javatechie.agents.*;
import com.javatechie.listener.DebugAgentListener;
import com.javatechie.tool.*;
import dev.langchain4j.agentic.AgenticServices;
import dev.langchain4j.agentic.supervisor.SupervisorAgent;
import dev.langchain4j.agentic.supervisor.SupervisorResponseStrategy;
import dev.langchain4j.model.chat.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AgentConfig {

    @Bean
    public OrderAgent orderAgent(
            ChatModel chatModel,
            OrderTools orderTools) {

        return AgenticServices
                .agentBuilder(OrderAgent.class)
                .chatModel(chatModel)
                .tools(orderTools)
                .outputKey("orderDetails")
                .build();
    }

    @Bean
    public RefundAgent refundAgent(
            ChatModel chatModel,
            RefundTool refundTool) {

        return AgenticServices
                .agentBuilder(RefundAgent.class)
                .chatModel(chatModel)
                .tools(refundTool)
                .outputKey("refundDecision")
                .build();
    }

    @Bean
    public ResponseAgent responseAgent(
            ChatModel chatModel) {

        return AgenticServices
                .agentBuilder(ResponseAgent.class)
                .chatModel(chatModel)
                .outputKey("finalResponse")
                .build();
    }

    @Bean
    public ShippingAgent shippingAgent(
            ChatModel chatModel,
            ShippingTools shippingTools) {

        return AgenticServices
                .agentBuilder(ShippingAgent.class)
                .chatModel(chatModel)
                .tools(shippingTools)
                .outputKey("shippingDetails")
                .build();
    }

//     @Bean
//     public WorkflowSupportAgent workflowSupportAgent(OrderAgent orderAgent,
//                                                      RefundAgent refundAgent,
//                                                      ResponseAgent responseAgent) {
//         return AgenticServices
//                 .sequenceBuilder(WorkflowSupportAgent.class)
//                 .subAgents(orderAgent, refundAgent, responseAgent)
//                 .outputKey("finalResponse")
//                 .listener(new DebugAgentListener())
//                 .build();

//     }

    @Bean
    public HumanInTheLoop refundApproval() {

        return AgenticServices
                .humanInTheLoopBuilder()

                .description("""
                    Ask a human for approval ONLY when:
                    1. The customer wants to actually process/execute a refund.
                    2. RefundAgent has already confirmed that the order
                       is eligible for refund.

                    Never ask for human approval when the customer
                    is only asking whether a refund is possible.

                    This approval MUST happen before executeRefund.
                    """)

                .inputKeys(
                        String.class, "request",
                        String.class, "orderDetails",
                        RefundDecision.class, "refundDecision"
                )

                .outputKey("humanApproval")

                .responseProvider(scope -> {

                    RefundDecision decision =
                            scope.readState(
                                    "refundDecision",
                                    new RefundDecision(
                                            false,
                                            "Refund eligibility not available"
                                    )
                            );

                    if (!decision.eligible()) {

                        System.out.println(
                                "\nRefund is NOT eligible."
                        );

                        return "NOT_REQUIRED";
                    }

                    String orderDetails =
                            scope.readState(
                                    "orderDetails",
                                    ""
                            );

                    System.out.println();
                    System.out.println(
                            "======================================"
                    );
                    System.out.println(
                            "       REFUND APPROVAL REQUIRED"
                    );
                    System.out.println(
                            "======================================"
                    );

                    System.out.println(orderDetails);

                    System.out.println(
                            "\nRefund Eligibility : "
                                    + decision.eligible()
                    );

                    System.out.println(
                            "Reason             : "
                                    + decision.reason()
                    );

                    System.out.print(
                            "\nApprove refund? (APPROVE / REJECT): "
                    );

                    try {

                        BufferedReader reader =
                                new BufferedReader(
                                        new InputStreamReader(System.in)
                                );

                        String approval =
                                reader.readLine();

                        if (approval == null) {
                            return "REJECT";
                        }

                        return "APPROVE".equalsIgnoreCase(
                                approval.trim()
                        )
                                ? "APPROVE"
                                : "REJECT";

                    } catch (IOException e) {

                        throw new RuntimeException(
                                "Failed to read approval",
                                e
                        );
                    }
                })

                .build();
    }


    @Bean
    public SupervisorAgent superVisorAgent(
            ChatModel chatModel,
            OrderAgent orderAgent,
            RefundAgent refundAgent,
            ResponseAgent responseAgent,
            ShippingAgent shippingAgent) {

        return AgenticServices
                .supervisorBuilder()
                .chatModel(chatModel)
                .subAgents(orderAgent,
                        refundAgent,
                        responseAgent,
                        shippingAgent)
                .responseStrategy(SupervisorResponseStrategy.LAST)
                .build();
    }
}