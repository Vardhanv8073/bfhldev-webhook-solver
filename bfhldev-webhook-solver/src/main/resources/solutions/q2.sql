POST https://bfhldevapigw.healthrx.co.in/hiring/testWebhook/JAVA

Headers :
Authorization : eyJhbGciOiJIUzI1NiJ9.eyJyZWdObyI6IlUyNVVWMjJUMDQwMDc0IiwibmFtZSI6IlZhcmRoYW4gViIsImVtYWlsIjoidmFyZGhhbi52QGNhbXB1c3V2Y2UuaW4iLCJzdWIiOiJ3ZWJob29rLXVzZXIiLCJpYXQiOjE3NjI4NTU5NjYsImV4cCI6MTc2Mjg1Njg2Nn0.7_9zcQ4EtS5YkimYpdo92VwPHx0Xj4KkifZe8DozLBA
Content-Type: application/json
Body :
{
" finalQuery ": " 
SELECT 
    e1.EMP_ID,
    e1.FIRST_NAME,
    e1.LAST_NAME,
    d.DEPARTMENT_NAME,
    COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
FROM EMPLOYEE e1
JOIN DEPARTMENT d 
    ON e1.DEPARTMENT = d.DEPARTMENT_ID
LEFT JOIN EMPLOYEE e2 
    ON e1.DEPARTMENT = e2.DEPARTMENT
   AND e2.DOB > e1.DOB   -- Younger employees (Born after e1)
GROUP BY 
    e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
ORDER BY 
    e1.EMP_ID DESC; "
}








