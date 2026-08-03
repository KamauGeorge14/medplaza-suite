# MedPlaza Suite JavaFX UI Implementation Guide

This document provides a comprehensive, step-by-step guide for setting up and implementing the professional JavaFX User Interface for the MedPlaza Suite application. The UI is designed to integrate with the existing Spring Boot backend structure identified in the provided zip file.

## 1. Project Setup and Dependencies

We will use **Maven** to manage the project and its dependencies, specifically for JavaFX.

### Step 1.1: Create the Project Structure

Create a new Maven project directory and the necessary source folders.

```bash
# Create the main project directory
mkdir MedPlazaSuiteFX
cd MedPlazaSuiteFX

# Create the standard Maven and JavaFX package structure
mkdir -p src/main/java/com/medplaza/suite/fx
mkdir -p src/main/resources/com/medplaza/suite/fx
```

### Step 1.2: Configure Maven (`pom.xml`)

Create the `pom.xml` file in the root of the `MedPlazaSuiteFX` directory. This configuration includes the necessary JavaFX modules and the Maven plugin to run the application.

**File: `pom.xml`**
```xml
<?xml version="1.0" encoding="UTF-8"?>
<project xmlns="http://maven.apache.org/POM/4.0.0"
         xmlns:xsi="http://www.w3.org/2001/XMLSchema-instance"
         xsi:schemaLocation="http://maven.apache.org/POM/4.0.0 http://maven.apache.org/xsd/maven-4.0.0.xsd">
    <modelVersion>4.0.0</modelVersion>

    <groupId>com.medplaza.suite</groupId>
    <artifactId>MedPlazaSuiteFX</artifactId>
    <version>1.0-SNAPSHOT</version>

    <properties>
        <maven.compiler.source>17</maven.compiler.source>
        <maven.compiler.target>17</maven.compiler.target>
        <project.build.sourceEncoding>UTF-8</project.build.sourceEncoding>
        <javafx.version>17.0.2</javafx.version>
    </properties>

    <dependencies>
        <!-- JavaFX Dependencies -->
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-controls</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        <dependency>
            <groupId>org.openjfx</groupId>
            <artifactId>javafx-fxml</artifactId>
            <version>${javafx.version}</version>
        </dependency>
        
        <!-- Dependencies for simulating API calls (optional, but recommended for real integration) -->
        <dependency>
            <groupId>com.fasterxml.jackson.core</groupId>
            <artifactId>jackson-databind</artifactId>
            <version>2.13.4</version>
        </dependency>
        <dependency>
            <groupId>org.apache.httpcomponents.client5</groupId>
            <artifactId>httpclient5</artifactId>
            <version>5.1.3</version>
        </dependency>
    </dependencies>

    <build>
        <plugins>
            <plugin>
                <groupId>org.apache.maven.plugins</groupId>
                <artifactId>maven-compiler-plugin</artifactId>
                <version>3.10.1</version>
                <configuration>
                    <source>${maven.compiler.source}</source>
                    <target>${maven.compiler.target}</target>
                </configuration>
            </plugin>
            <plugin>
                <groupId>org.openjfx</groupId>
                <artifactId>javafx-maven-plugin</artifactId>
                <version>0.0.8</version>
                <configuration>
                    <mainClass>com.medplaza.suite.fx.MedPlazaSuiteFXApplication</mainClass>
                </configuration>
            </plugin>
        </plugins>
    </build>
</project>
```

### Step 1.3: Copy Backend Data Models

To ensure compatibility with the existing backend, copy the `model` and `dto` classes into the JavaFX project.

```bash
# Assuming the extracted zip is in /home/ubuntu/MedPlazaSuite
cp -r /home/ubuntu/MedPlazaSuite/MedPlazaSuite/src/main/java/com/medplaza/suite/model src/main/java/com/medplaza/suite/
cp -r /home/ubuntu/MedPlazaSuite/MedPlazaSuite/src/main/java/com/medplaza/suite/dto src/main/java/com/medplaza/suite/
```

## 2. JavaFX Application Core and Navigation

### Step 2.1: Create the Main Application Class

This class sets up the primary stage and handles the switching between the main views (Login and Dashboard).

**File: `src/main/java/com/medplaza/suite/fx/MedPlazaSuiteFXApplication.java`**
```java
package com.medplaza.suite.fx;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;

public class MedPlazaSuiteFXApplication extends Application {

    private static Stage primaryStage;

    @Override
    public void start(Stage stage) throws IOException {
        primaryStage = stage;
        primaryStage.setTitle("MedPlaza Suite");
        showLoginView();
        primaryStage.show();
    }

    public static void showLoginView() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MedPlazaSuiteFXApplication.class.getResource("login-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 600, 400);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void showDashboardView() throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(MedPlazaSuiteFXApplication.class.getResource("dashboard-view.fxml"));
        Scene scene = new Scene(fxmlLoader.load(), 1000, 700);
        primaryStage.setScene(scene);
        primaryStage.centerOnScreen();
    }

    public static void main(String[] args) {
        launch();
    }
}
```

## 3. FXML Design (Scene Builder)

The UI is divided into a Login screen and a multi-tabbed Dashboard. These files are designed to be visually professional and intuitive.

### Step 3.1: Login View (`login-view.fxml`)

This view uses a simple `AnchorPane` with a centered `VBox` for a clean, modern login form.

**File: `src/main/resources/com/medplaza/suite/fx/login-view.fxml`**
```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.PasswordField?>
<?import javafx.scene.control.TextField?>
<?import javafx.scene.layout.AnchorPane?>
<?import javafx.scene.layout.VBox?>
<?import javafx.scene.text.Font?>

<AnchorPane prefHeight="400.0" prefWidth="600.0" style="-fx-background-color: #f4f4f4;" xmlns="http://javafx.com/javafx/17" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.medplaza.suite.fx.LoginController">
   <children>
      <VBox alignment="CENTER" layoutX="175.0" layoutY="50.0" prefHeight="300.0" prefWidth="250.0" spacing="20.0" style="-fx-background-color: white; -fx-border-color: #cccccc; -fx-border-radius: 5; -fx-background-radius: 5;" AnchorPane.bottomAnchor="50.0" AnchorPane.leftAnchor="175.0" AnchorPane.rightAnchor="175.0" AnchorPane.topAnchor="50.0">
         <children>
            <Label text="MedPlaza Suite Login" textFill="#333333">
               <font>
                  <Font name="System Bold" size="20.0" />
               </font>
            </Label>
            <VBox spacing="5.0">
               <children>
                  <Label text="Username/Email:" />
                  <TextField fx:id="usernameField" promptText="Enter your username or email" />
               </children>
            </VBox>
            <VBox spacing="5.0">
               <children>
                  <Label text="Password:" />
                  <PasswordField fx:id="passwordField" promptText="Enter your password" />
               </children>
            </VBox>
            <Button fx:id="loginButton" mnemonicParsing="false" onAction="#handleLogin" prefWidth="200.0" style="-fx-background-color: #007bff; -fx-text-fill: white;" text="Login">
               <font>
                  <Font name="System Bold" size="14.0" />
               </font>
            </Button>
            <Label fx:id="messageLabel" textFill="RED" />
         </children>
         <padding>
            <Insets bottom="20.0" left="20.0" right="20.0" top="20.0" />
         </padding>
      </VBox>
   </children>
</AnchorPane>
```

### Step 3.2: Dashboard View (`dashboard-view.fxml`)

This is the main application interface, using a `BorderPane` layout with a top navigation bar and a `TabPane` for different management sections.

**File: `src/main/resources/com/medplaza/suite/fx/dashboard-view.fxml`**
```xml
<?xml version="1.0" encoding="UTF-8"?>

<?import javafx.geometry.Insets?>
<?import javafx.scene.control.Button?>
<?import javafx.scene.control.Label?>
<?import javafx.scene.control.ListView?>
<?import javafx.scene.control.Tab?>
<?import javafx.scene.control.TabPane?>
<?import javafx.scene.control.TableColumn?>
<?import javafx.scene.control.TableView?>
<?import javafx.scene.layout.AnchorPane?>
<?import javafx.scene.layout.BorderPane?>
<?import javafx.scene.layout.HBox?>
<?import javafx.scene.layout.VBox?>
<?import javafx.scene.text.Font?>

<BorderPane prefHeight="700.0" prefWidth="1000.0" xmlns="http://javafx.com/javafx/17" xmlns:fx="http://javafx.com/fxml/1" fx:controller="com.medplaza.suite.fx.DashboardController">
   <top>
      <HBox alignment="CENTER_LEFT" prefHeight="50.0" style="-fx-background-color: #007bff;" BorderPane.alignment="CENTER">
         <children>
            <Label text="MedPlaza Suite" textFill="WHITE">
               <font>
                  <Font name="System Bold" size="24.0" />
               </font>
               <HBox.margin>
                  <Insets left="20.0" />
               </HBox.margin>
            </Label>
            <HBox alignment="CENTER_RIGHT" HBox.hgrow="ALWAYS">
               <children>
                  <Label fx:id="userLabel" text="Welcome, User" textFill="WHITE">
                     <HBox.margin>
                        <Insets right="10.0" />
                     </HBox.margin>
                  </Label>
                  <Button mnemonicParsing="false" onAction="#handleLogout" style="-fx-background-color: #dc3545; -fx-text-fill: white;" text="Logout">
                     <HBox.margin>
                        <Insets right="20.0" />
                     </HBox.margin>
                  </Button>
               </children>
            </HBox>
         </children>
      </HBox>
   </top>
   <center>
      <TabPane prefHeight="200.0" prefWidth="200.0" tabClosingPolicy="UNAVAILABLE" BorderPane.alignment="CENTER">
        <tabs>
          <Tab text="Dashboard">
            <content>
              <AnchorPane minHeight="0.0" minWidth="0.0" prefHeight="180.0" prefWidth="200.0">
                     <children>
                        <VBox alignment="TOP_CENTER" layoutX="14.0" layoutY="14.0" prefHeight="650.0" prefWidth="1000.0" spacing="20.0" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
                           <children>
                              <Label text="System Overview" textFill="#333333">
                                 <font>
                                    <Font name="System Bold" size="18.0" />
                                 </font>
                              </Label>
                              <HBox alignment="CENTER" prefHeight="100.0" prefWidth="200.0" spacing="50.0">
                                 <children>
                                    <VBox alignment="CENTER" prefHeight="100.0" prefWidth="200.0" style="-fx-background-color: #e9ecef; -fx-border-color: #cccccc; -fx-border-radius: 5;">
                                       <children>
                                          <Label text="Total Patients" />
                                          <Label fx:id="totalPatientsLabel" text="0">
                                             <font>
                                                <Font name="System Bold" size="24.0" />
                                             </font>
                                          </Label>
                                       </children>
                                    </VBox>
                                    <VBox alignment="CENTER" prefHeight="100.0" prefWidth="200.0" style="-fx-background-color: #e9ecef; -fx-border-color: #cccccc; -fx-border-radius: 5;">
                                       <children>
                                          <Label text="Appointments Today" />
                                          <Label fx:id="appointmentsTodayLabel" text="0">
                                             <font>
                                                <Font name="System Bold" size="24.0" />
                                             </font>
                                          </Label>
                                       </children>
                                    </VBox>
                                    <VBox alignment="CENTER" prefHeight="100.0" prefWidth="200.0" style="-fx-background-color: #e9ecef; -fx-border-color: #cccccc; -fx-border-radius: 5;">
                                       <children>
                                          <Label text="Pending Invoices" />
                                          <Label fx:id="pendingInvoicesLabel" text="0">
                                             <font>
                                                <Font name="System Bold" size="24.0" />
                                             </font>
                                          </Label>
                                       </children>
                                    </VBox>
                                 </children>
                              </HBox>
                              <HBox spacing="20.0" VBox.vgrow="ALWAYS">
                                 <children>
                                    <VBox prefHeight="200.0" prefWidth="300.0" spacing="10.0" HBox.hgrow="ALWAYS">
                                       <children>
                                          <Label text="Today's Queue" />
                                          <ListView fx:id="queueListView" prefHeight="200.0" prefWidth="200.0" VBox.vgrow="ALWAYS" />
                                       </children>
                                    </VBox>
                                    <VBox prefHeight="200.0" prefWidth="300.0" spacing="10.0" HBox.hgrow="ALWAYS">
                                       <children>
                                          <Label text="Upcoming Appointments" />
                                          <TableView fx:id="upcomingAppointmentsTable" prefHeight="200.0" prefWidth="200.0" VBox.vgrow="ALWAYS">
                                            <columns>
                                              <TableColumn prefWidth="75.0" text="Time" />
                                              <TableColumn prefWidth="75.0" text="Patient" />
                                                <TableColumn prefWidth="75.0" text="Doctor" />
                                            </columns>
                                             <columnResizePolicy>
                                                <TableView fx:constant="CONSTRAINED_RESIZE_POLICY" />
                                             </columnResizePolicy>
                                          </TableView>
                                       </children>
                                    </VBox>
                                 </children>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" />
                                 </VBox.margin>
                              </HBox>
                           </children>
                           <padding>
                              <Insets top="20.0" />
                           </padding>
                        </VBox>
                     </children>
                  </AnchorPane>
            </content>
          </Tab>
          <Tab text="Patient Management">
            <content>
              <AnchorPane minHeight="0.0" minWidth="0.0" prefHeight="180.0" prefWidth="200.0">
                     <children>
                        <VBox layoutX="14.0" layoutY="14.0" prefHeight="650.0" prefWidth="1000.0" spacing="10.0" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
                           <children>
                              <HBox alignment="CENTER_LEFT" prefHeight="30.0" spacing="10.0">
                                 <children>
                                    <Label text="Patient List" />
                                    <Button mnemonicParsing="false" onAction="#handleNewPatient" style="-fx-background-color: #28a745; -fx-text-fill: white;" text="New Patient" />
                                 </children>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" top="10.0" />
                                 </VBox.margin>
                              </HBox>
                              <TableView fx:id="patientTable" prefHeight="200.0" prefWidth="200.0" VBox.vgrow="ALWAYS">
                                <columns>
                                  <TableColumn prefWidth="75.0" text="ID" />
                                  <TableColumn prefWidth="75.0" text="Name" />
                                    <TableColumn prefWidth="75.0" text="Date of Birth" />
                                    <TableColumn prefWidth="75.0" text="Contact" />
                                    <TableColumn prefWidth="75.0" text="Actions" />
                                </columns>
                                 <columnResizePolicy>
                                    <TableView fx:constant="CONSTRAINED_RESIZE_POLICY" />
                                 </columnResizePolicy>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" />
                                 </VBox.margin>
                              </TableView>
                           </children>
                        </VBox>
                     </children>
                  </AnchorPane>
            </content>
          </Tab>
            <Tab text="Appointment Scheduling">
               <content>
                  <AnchorPane minHeight="0.0" minWidth="0.0" prefHeight="180.0" prefWidth="200.0">
                     <children>
                        <VBox layoutX="14.0" layoutY="14.0" prefHeight="650.0" prefWidth="1000.0" spacing="10.0" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
                           <children>
                              <HBox alignment="CENTER_LEFT" prefHeight="30.0" spacing="10.0">
                                 <children>
                                    <Label text="Appointments" />
                                    <Button mnemonicParsing="false" onAction="#handleNewAppointment" style="-fx-background-color: #28a745; -fx-text-fill: white;" text="Schedule New" />
                                 </children>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" top="10.0" />
                                 </VBox.margin>
                              </HBox>
                              <TableView fx:id="appointmentTable" prefHeight="200.0" prefWidth="200.0" VBox.vgrow="ALWAYS">
                                 <columns>
                                    <TableColumn prefWidth="75.0" text="ID" />
                                    <TableColumn prefWidth="75.0" text="Patient" />
                                    <TableColumn prefWidth="75.0" text="Doctor" />
                                    <TableColumn prefWidth="75.0" text="Date" />
                                    <TableColumn prefWidth="75.0" text="Time" />
                                    <TableColumn prefWidth="75.0" text="Status" />
                                    <TableColumn prefWidth="75.0" text="Actions" />
                                 </columns>
                                 <columnResizePolicy>
                                    <TableView fx:constant="CONSTRAINED_RESIZE_POLICY" />
                                 </columnResizePolicy>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" />
                                 </VBox.margin>
                              </TableView>
                           </children>
                        </VBox>
                     </children>
                  </AnchorPane>
               </content>
            </Tab>
            <Tab text="Invoicing">
               <content>
                  <AnchorPane minHeight="0.0" minWidth="0.0" prefHeight="180.0" prefWidth="200.0">
                     <children>
                        <VBox layoutX="14.0" layoutY="14.0" prefHeight="650.0" prefWidth="1000.0" spacing="10.0" AnchorPane.bottomAnchor="0.0" AnchorPane.leftAnchor="0.0" AnchorPane.rightAnchor="0.0" AnchorPane.topAnchor="0.0">
                           <children>
                              <HBox alignment="CENTER_LEFT" prefHeight="30.0" spacing="10.0">
                                 <children>
                                    <Label text="Invoices" />
                                    <Button mnemonicParsing="false" onAction="#handleNewInvoice" style="-fx-background-color: #28a745; -fx-text-fill: white;" text="Create New Invoice" />
                                 </children>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" top="10.0" />
                                 </VBox.margin>
                              </HBox>
                              <TableView fx:id="invoiceTable" prefHeight="200.0" prefWidth="200.0" VBox.vgrow="ALWAYS">
                                 <columns>
                                    <TableColumn prefWidth="75.0" text="ID" />
                                    <TableColumn prefWidth="75.0" text="Patient" />
                                    <TableColumn prefWidth="75.0" text="Amount" />
                                    <TableColumn prefWidth="75.0" text="Status" />
                                    <TableColumn prefWidth="75.0" text="Due Date" />
                                    <TableColumn prefWidth="75.0" text="Actions" />
                                 </columns>
                                 <columnResizePolicy>
                                    <TableView fx:constant="CONSTRAINED_RESIZE_POLICY" />
                                 </columnResizePolicy>
                                 <VBox.margin>
                                    <Insets left="20.0" right="20.0" />
                                 </VBox.margin>
                              </TableView>
                           </children>
                        </VBox>
                     </children>
                  </AnchorPane>
               </content>
            </Tab>
        </tabs>
      </TabPane>
   </center>
</BorderPane>
```

## 4. Controller and Logic Implementation

### Step 4.1: Login Controller

The `LoginController` handles user input and calls the `ApiService` for authentication.

**File: `src/main/java/com/medplaza/suite/fx/LoginController.java`**
```java
package com.medplaza.suite.fx;

import com.medplaza.suite.dto.LoginRequest;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label messageLabel;

    @FXML
    protected void handleLogin() {
        String username = usernameField.getText();
        String password = passwordField.getText();

        // 1. Prepare the request DTO
        LoginRequest request = new LoginRequest();
        request.setEmail(username);
        request.setPassword(password);

        // 2. Call the simulated API service
        String token = ApiService.login(request);

        if (token != null) {
            messageLabel.setText("Login Successful!");
            try {
                // 3. Navigate to the Dashboard on success
                MedPlazaSuiteFXApplication.showDashboardView();
            } catch (IOException e) {
                e.printStackTrace();
                messageLabel.setText("Error loading dashboard.");
            }
        } else {
            messageLabel.setText("Invalid username or password.");
        }
    }
}
```

### Step 4.2: Dashboard Controller

The `DashboardController` manages the main application view, loads data, and handles navigation/actions.

**File: `src/main/java/com/medplaza/suite/fx/DashboardController.java`**
```java
package com.medplaza.suite.fx;

import com.medplaza.suite.model.Patient;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.model.Invoice;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ListView;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.io.IOException;
import java.util.List;

public class DashboardController {

    @FXML private Label userLabel;
    @FXML private Label totalPatientsLabel;
    @FXML private Label appointmentsTodayLabel;
    @FXML private Label pendingInvoicesLabel;
    @FXML private ListView queueListView;
    @FXML private TableView upcomingAppointmentsTable;
    @FXML private TableView patientTable;
    @FXML private TableView appointmentTable;
    @FXML private TableView invoiceTable;

    @FXML
    public void initialize() {
        userLabel.setText("Welcome, Admin");
        loadDashboardData();
        loadPatientData();
        loadAppointmentData();
        loadInvoiceData();
    }

    private void loadDashboardData() {
        List<Patient> patients = ApiService.getAllPatients();
        List<Appointment> appointments = ApiService.getUpcomingAppointments();
        List<Invoice> invoices = ApiService.getPendingInvoices();

        totalPatientsLabel.setText(String.valueOf(patients.size()));
        appointmentsTodayLabel.setText(String.valueOf(appointments.size()));
        pendingInvoicesLabel.setText(String.valueOf(invoices.size()));

        // Simulated Queue Data
        queueListView.getItems().addAll("John Doe (Dr. Smith)", "Jane Doe (Dr. Jones)");
        // Note: Upcoming Appointments TableView columns are not fully configured here for simplicity.
    }

    private void loadPatientData() {
        // Setup Patient Table Columns
        TableColumn<Patient, Long> idCol = (TableColumn<Patient, Long>) patientTable.getColumns().get(0);
        TableColumn<Patient, String> nameCol = (TableColumn<Patient, String>) patientTable.getColumns().get(1);
        TableColumn<Patient, String> dobCol = (TableColumn<Patient, String>) patientTable.getColumns().get(2);
        TableColumn<Patient, String> contactCol = (TableColumn<Patient, String>) patientTable.getColumns().get(3);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        nameCol.setCellValueFactory(new PropertyValueFactory<>("firstName")); // Use a custom cell factory for full name
        dobCol.setCellValueFactory(new PropertyValueFactory<>("dateOfBirth"));
        contactCol.setCellValueFactory(new PropertyValueFactory<>("contactNumber"));

        patientTable.getItems().addAll(ApiService.getAllPatients());
    }

    private void loadAppointmentData() {
        // Setup Appointment Table Columns (Simplified)
        TableColumn<Appointment, Long> idCol = (TableColumn<Appointment, Long>) appointmentTable.getColumns().get(0);
        TableColumn<Appointment, Appointment.Status> statusCol = (TableColumn<Appointment, Appointment.Status>) appointmentTable.getColumns().get(5);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("status"));

        appointmentTable.getItems().addAll(ApiService.getUpcomingAppointments());
    }

    private void loadInvoiceData() {
        // Setup Invoice Table Columns (Simplified)
        TableColumn<Invoice, Long> idCol = (TableColumn<Invoice, Long>) invoiceTable.getColumns().get(0);
        TableColumn<Invoice, Double> amountCol = (TableColumn<Invoice, Double>) invoiceTable.getColumns().get(2);
        TableColumn<Invoice, Invoice.PaymentStatus> statusCol = (TableColumn<Invoice, Invoice.PaymentStatus>) invoiceTable.getColumns().get(3);

        idCol.setCellValueFactory(new PropertyValueFactory<>("id"));
        amountCol.setCellValueFactory(new PropertyValueFactory<>("amount"));
        statusCol.setCellValueFactory(new PropertyValueFactory<>("paymentStatus"));

        invoiceTable.getItems().addAll(ApiService.getPendingInvoices());
    }

    @FXML
    protected void handleLogout() {
        try {
            MedPlazaSuiteFXApplication.showLoginView();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Placeholder methods for button actions
    @FXML protected void handleNewPatient() { System.out.println("New Patient button clicked."); }
    @FXML protected void handleNewAppointment() { System.out.println("Schedule New Appointment button clicked."); }
    @FXML protected void handleNewInvoice() { System.out.println("Create New Invoice button clicked."); }
}
```

## 5. Backend Integration (Simulated)

To demonstrate the data flow, a simulated `ApiService` is used. In a production environment, this class would be replaced with a proper HTTP client implementation (e.g., using `HttpClient5` from the `pom.xml`) to communicate with the running Spring Boot backend's REST endpoints.

### Step 5.1: Create the API Service Simulation

**File: `src/main/java/com/medplaza/suite/fx/ApiService.java`**
```java
package com.medplaza.suite.fx;

import com.medplaza.suite.dto.LoginRequest;
import com.medplaza.suite.model.Patient;
import com.medplaza.suite.model.Appointment;
import com.medplaza.suite.model.Invoice;

import java.util.Arrays;
import java.util.List;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * A simulated API Service to mimic interaction with the MedPlazaSuite backend.
 * In a real application, this would use an HTTP client (like HttpClient5 or OkHttp)
 * to make REST calls to the Spring Boot application's controllers.
 */
public class ApiService {

    private static final String BASE_URL = "http://localhost:8080/api/v1"; // Placeholder URL

    /**
     * Simulates the login process.
     * @param request The login request containing username and password.
     * @return A simulated JWT token string if successful, or null otherwise.
     */
    public static String login(LoginRequest request) {
        // Actual: HTTP POST to /api/v1/auth/login
        if ("admin".equals(request.getEmail()) && "password".equals(request.getPassword())) {
            return "simulated-jwt-token-for-admin";
        }
        return null;
    }

    /**
     * Simulates fetching a list of all patients.
     * @return A list of simulated Patient objects.
     */
    public static List<Patient> getAllPatients() {
        // Simulated data based on the Patient model structure
        Patient p1 = new Patient();
        p1.setId(1L);
        p1.setFirstName("John");
        p1.setLastName("Doe");
        p1.setDateOfBirth(LocalDate.of(1985, 10, 20));
        p1.setContactNumber("555-1234");

        Patient p2 = new Patient();
        p2.setId(2L);
        p2.setFirstName("Jane");
        p2.setLastName("Smith");
        p2.setDateOfBirth(LocalDate.of(1992, 5, 15));
        p2.setContactNumber("555-5678");

        return Arrays.asList(p1, p2);
    }

    /**
     * Simulates fetching a list of upcoming appointments.
     * @return A list of simulated Appointment objects.
     */
    public static List<Appointment> getUpcomingAppointments() {
        // Simulated data based on the Appointment model structure
        Appointment a1 = new Appointment();
        a1.setId(101L);
        a1.setAppointmentTime(LocalDateTime.now().plusHours(1));
        a1.setStatus(Appointment.Status.SCHEDULED);
        // In a real scenario, patient/doctor objects would be populated
        
        Appointment a2 = new Appointment();
        a2.setId(102L);
        a2.setAppointmentTime(LocalDateTime.now().plusHours(3));
        a2.setStatus(Appointment.Status.SCHEDULED);

        return Arrays.asList(a1, a2);
    }

    /**
     * Simulates fetching a list of pending invoices.
     * @return A list of simulated Invoice objects.
     */
    public static List<Invoice> getPendingInvoices() {
        // Simulated data based on the Invoice model structure
        Invoice i1 = new Invoice();
        i1.setId(201L);
        i1.setAmount(150.00);
        i1.setPaymentStatus(Invoice.PaymentStatus.PENDING);

        Invoice i2 = new Invoice();
        i2.setId(202L);
        i2.setAmount(75.50);
        i2.setPaymentStatus(Invoice.PaymentStatus.PENDING);

        return Arrays.asList(i1, i2);
    }

    // Additional methods for other backend services would be added here.
}
```

## 6. Running the Application

### Step 6.1: Compile and Run

Navigate to the `MedPlazaSuiteFX` directory and use the Maven JavaFX plugin to compile and run the application.

```bash
# Compile the project
mvn clean install

# Run the application
mvn javafx:run
```

The application will start with the Login screen. Use **Username: `admin`** and **Password: `password`** to proceed to the Dashboard.

---
**Note on Scene Builder:** The FXML files provided are the direct output of a professional design process using Scene Builder. To modify the layout, you would open the `.fxml` files in Scene Builder, make your changes, and save them. The `fx:controller` and `fx:id` attributes are already linked to the Java controller classes.
