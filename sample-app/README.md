# Field Desk

Sample wholesale order desk for the Virtual Appliance PoV playbook. Tomcat 9, Java 17, MySQL 8.

Build steps live in the playbook chapter [Field Desk](../field-desk.html). Short version:

1. Load `sql/01_schema.sql` and `sql/02_seed.sql` into a database named `fielddesk`.
2. Copy `web/WEB-INF/db.properties.example` to `web/WEB-INF/db.properties` and set the password locally. That file is gitignored.
3. Put MySQL Connector/J in Tomcat's `lib` directory.
4. `TOMCAT_HOME=/path/to/tomcat ./build.sh`
5. Copy `build/fielddesk.war` to Tomcat `webapps/` and start Tomcat.
6. Open `http://<host>:8080/fielddesk/catalog`.

`scripts/generate-load.sh` repeats the catalog, a priced product, a good checkout, the unknown sku, and the Monday report.
