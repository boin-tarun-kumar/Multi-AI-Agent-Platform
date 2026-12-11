INSERT IGNORE INTO orders (order_id, customerName, productName, status, currentLocation, expectedDelivery, totalAmount, paymentStatus) VALUES
('ORD-1001', 'Aarav Sharma', 'MacBook Pro 14-inch', 'SHIPPED', 'Hyderabad Hub', '2026-12-14', 169900.00, 'PAID'),
('ORD-1002', 'Priya Nair', 'Sony WH-1000XM5 Headphones', 'OUT_FOR_DELIVERY', 'LB Nagar Dispatch Center', '2026-12-10', 29990.00, 'PAID'),
('ORD-1003', 'Rohan Verma', 'Mechanical Gaming Keyboard', 'PROCESSING', 'Bengaluru Warehouse', '2026-12-16', 8499.50, 'PENDING'),
('ORD-1004', 'Sneha Reddy', 'Dell UltraSharp 27 Monitor', 'DELIVERED', 'Gachibowli, Hyderabad', '2026-12-08', 42500.00, 'PAID'),
('ORD-1005', 'Vikram Rao', 'iPad Air M2', 'CANCELLED', 'Mumbai Fulfillment Center', '2026-12-15', 59900.00, 'REFUNDED');

INSERT IGNORE INTO refund_policy (orderStatus, eligible, message) VALUES
('PROCESSING', 1, 'Order has not shipped yet. Full refund is eligible upon immediate cancellation.'),
('SHIPPED', 0, 'Order is currently in transit. Refunds can only be requested after delivery or return-to-origin.'),
('OUT_FOR_DELIVERY', 0, 'Order is out for delivery today. Please refuse delivery or initiate a return once delivered.'),
('DELIVERED', 1, 'Eligible for a full refund within 7 days of delivery if the item is unused and in original packaging.'),
('CANCELLED', 0, 'This order is already cancelled. Any paid amount has been or is being automatically refunded.');

INSERT IGNORE INTO shipment_tracking (order_id, carrier, tracking_number, current_location, estimated_delivery, shipment_status) VALUES
('ORD-1001', 'Blue Dart', 'BD-987654321', 'Hyderabad Hub', '2026-12-14', 'IN_TRANSIT'),
('ORD-1002', 'Delhivery', 'DLV-456789123', 'LB Nagar Dispatch Center', '2026-12-10', 'OUT_FOR_DELIVERY'),
('ORD-1003', 'DTDC', 'DTDC-112233445', 'Bengaluru Warehouse', '2026-12-16', 'LABEL_CREATED'),
('ORD-1004', 'Blue Dart', 'BD-556677889', 'Gachibowli, Hyderabad', '2026-12-08', 'DELIVERED'),
('ORD-1005', 'Ecom Express', 'ECM-998877665', 'Mumbai Fulfillment Center', '2026-12-15', 'CANCELLED');
