    package service;

        import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
        import com.google.api.client.googleapis.json.GoogleJsonError;
        import com.google.api.client.googleapis.json.GoogleJsonResponseException;
        import com.google.api.client.http.HttpRequestInitializer;
        import com.google.api.client.http.HttpTransport;
        import com.google.api.client.json.JsonFactory;
        import com.google.api.client.json.gson.GsonFactory;
        import com.google.api.services.sheets.v4.Sheets;

        import com.google.api.services.sheets.v4.SheetsScopes;
        import com.google.api.services.sheets.v4.model.ValueRange;
        import com.google.auth.http.HttpCredentialsAdapter;
        import com.google.auth.oauth2.GoogleCredentials;
        import entity.FeedbackEntity;

        import java.io.IOException;
        import java.io.InputStream;
        import java.security.GeneralSecurityException;
        import java.util.List;

        public class GoogleSheetsService {
            private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();
            private static final List<String> SCOPES = List.of(SheetsScopes.SPREADSHEETS);
            private static final String CREDENTIALS_FILE_PATH = "credentials.json";
            private final String spreadsheetId;
            private final String range;
            private final String valueInputOption = "USER_ENTERED";
            private final Sheets sheetsService;

            public GoogleSheetsService(String spreadsheetId, String range) throws GeneralSecurityException, IOException  {
                this.spreadsheetId = spreadsheetId;
                this.range = range;

                // 1. Створюємо ПРАВИЛЬНИЙ "довірений" транспорт
                HttpTransport httpTransport = GoogleNetHttpTransport.newTrustedTransport();

                // 2. Знаходимо credentials
                InputStream credentialsStream = GoogleSheetsService.class.getClassLoader().getResourceAsStream(CREDENTIALS_FILE_PATH);
                if (credentialsStream == null) {
                    System.err.println("!!! [GSHEETS] FATAL: Resource not found: " + CREDENTIALS_FILE_PATH);
                    throw new IOException("Resource not found: " + CREDENTIALS_FILE_PATH);
                }

                GoogleCredentials credentials = GoogleCredentials.fromStream(credentialsStream).createScoped(SCOPES);
                HttpRequestInitializer requestInitializer = new HttpCredentialsAdapter(credentials);

                this.sheetsService = new Sheets.Builder(httpTransport,
                        JSON_FACTORY,
                        requestInitializer)
                        .setApplicationName("Feedback Bot")
                        .build();

            }



            public void appendRow(FeedbackEntity feedback) throws IOException {
                System.out.println(1);

                System.out.println(4);
                try {
                    System.out.println(5);
                    List<Object> newRow = List.of(
                            feedback.getUser().getRole(),
                            feedback.getUser().getBranch(),
                            feedback.getFeedbackText(),
                            feedback.getFeedbackMood().name(),
                            feedback.getCriticality(),
                            feedback.getSuggestion()
                    );
                    List<List<Object>> values = List.of(newRow);
                    ValueRange body = new ValueRange()
                            .setValues(values);
                    sheetsService.spreadsheets().values().append(spreadsheetId, range, body)
                            .setValueInputOption(valueInputOption)
                            .execute();
                } catch (GoogleJsonResponseException e) {
                    GoogleJsonError error = e.getDetails();
                    if (error.getCode() == 404) {
                        System.out.printf("Spreadsheet not found with id '%s'.\n", spreadsheetId);
                    } else {
                        throw e;
                    }
                }
            }
        }
