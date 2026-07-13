SELECT
    r.reservation_id,
    g.guest_id,
    CONCAT(g.first_name, ' ', g.last_name) AS guest_name,
    g.email,
    g.phone,
    rm.room_number,
    rm.room_type,
    rm.price_per_night,
    r.check_in_date,
    r.check_out_date,
    DATEDIFF(r.check_out_date, r.check_in_date) AS nights_stayed,
    r.total_amount,
    r.status AS reservation_status
FROM reservations r
INNER JOIN guests g ON r.guest_id = g.guest_id
INNER JOIN rooms rm ON r.room_number = rm.room_number
ORDER BY r.check_in_date DESC;
