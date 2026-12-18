USE order_service;
DELIMITER //
CREATE PROCEDURE sp_place_order(
  IN p_customer_name VARCHAR(100),
  IN p_product_id INT,
  IN p_quantity INT,
  OUT p_order_id BIGINT,
  OUT p_result VARCHAR(30),
  OUT p_message VARCHAR(255)
)
proc: BEGIN
  DECLARE v_stock INT DEFAULT NULL;
  DECLARE v_price DECIMAL(10,2) DEFAULT NULL;
  DECLARE EXIT HANDLER FOR SQLEXCEPTION
  BEGIN
    ROLLBACK;
    SET p_order_id = NULL;
    SET p_result = 'ERROR';
    SET p_message = 'Database error; transaction rolled back';
  END;

  SET p_order_id = NULL;
  SET p_result = 'ERROR';
  SET p_message = 'Order was not placed';

  START TRANSACTION;
  SELECT stock, unit_price INTO v_stock, v_price
    FROM products WHERE product_id = p_product_id FOR UPDATE;

  IF v_stock IS NULL THEN
    ROLLBACK;
    SET p_message = 'Product not found';
    LEAVE proc;
  END IF;

  IF p_quantity <= 0 OR v_stock < p_quantity THEN
    ROLLBACK;
    SET p_result = 'INSUFFICIENT_STOCK';
    SET p_message = CONCAT('Insufficient stock. Available=', v_stock);
    LEAVE proc;
  END IF;

  UPDATE products SET stock = stock - p_quantity WHERE product_id = p_product_id;
  INSERT INTO orders(customer_name, product_id, quantity, total_amount, status)
    VALUES(p_customer_name, p_product_id, p_quantity, v_price * p_quantity, 'PLACED');

  SET p_order_id = LAST_INSERT_ID();
  SET p_result = 'SUCCESS';
  SET p_message = 'Order placed';
  COMMIT;
END//
DELIMITER ;
