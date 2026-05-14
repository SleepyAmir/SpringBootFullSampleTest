# در صورتی که maven درست لود نشد :
- mvn clean install -U
- rmdir /s /q %USERPROFILE%\.m2\repository\org\springframework\boot\spring-boot-starter-parent\4.0.5

# تست نصب MySql روی Docker :

- docker run -d --name mysql8 -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root123 -e MYSQL_DATABASE=springboot_db mysql:8.0
  -  پارامترها:
    - -d: اجرا در پس‌زمینه (detached)
    - --name mysql8: نام کانتینر
    - -p 3306:3306: مپ کردن پورت
    - -e MYSQL_ROOT_PASSWORD=root123: رمز ریشه
    - -e MYSQL_DATABASE=springboot_db: ایجاد دیتابیس اولیه
  
  - docker exec -it mysql8 mysql -uroot -proot123

# - Docker:
  - docker-compose up -d --build app
  - docker-compose up -d 
  - docker-compose logs -f
  - docker-compose logs -f mysql
  - docker-compose down 
  - docker-compose down -v
#
  - docker exec -it springboot_app sh
  - ping mysql
#
  - docker exec -it springboot_mysql mysql -uroot -proot123 -e "SELECT Host, User FROM mysql.user;"
  - docker exec -it springboot_mysql mysql -uroot -proot123 -e "SHOW GRANTS FOR 'springuser'@'%';"


  - docker save -o c:\root\SpringBootFullSample.tar springbootfullsample-app:latest
  - docker save -o c:\root\MySQL8.0.tar mysql:8.0
