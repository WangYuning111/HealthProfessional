package com.health.app.web;

import com.health.app.model.Appointment;
import com.health.app.model.HealthProfessional;
import com.health.app.service.AppointmentService;
import com.health.app.service.DoctorService;
import com.health.app.service.ReportService;
import com.health.app.service.SystemService;
import com.health.app.web.JsonUtil;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

import com.health.app.repository.AppointmentRepository;
import com.health.app.repository.DoctorRepository;

/**
 * 零依赖 JDK HttpServer Web 服务器。
 * 提供静态资源、REST API 与简易登录态管理。
 */
public class WebServer {

    private static final int PORT = 8080;
    private static final String WEB_ROOT = "web";
    private static final String DEFAULT_USER = "admin";
    private static final String DEFAULT_PASS = "admin123";

    private final DoctorService doctorService;
    private final AppointmentService appointmentService;
    private final ReportService reportService;
    private final SystemService systemService;

    private final Map<String, String> sessions = new ConcurrentHashMap<>();

    public WebServer(DoctorService doctorService, AppointmentService appointmentService,
                     ReportService reportService, SystemService systemService) {
        this.doctorService = doctorService;
        this.appointmentService = appointmentService;
        this.reportService = reportService;
        this.systemService = systemService;
    }

    public void start() throws IOException {
        HttpServer server = HttpServer.create(new InetSocketAddress(PORT), 0);
        server.createContext("/api", new ApiHandler());
        server.createContext("/", new StaticHandler());
        server.setExecutor(Executors.newFixedThreadPool(10));
        server.start();
        System.out.println("Web server started at http://localhost:" + PORT);
        System.out.println("Login: " + DEFAULT_USER + " / " + DEFAULT_PASS);
    }

    private class ApiHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String method = exchange.getRequestMethod().toUpperCase();
            String path = exchange.getRequestURI().getPath();
            addSecurityHeaders(exchange);

            if ("OPTIONS".equals(method)) {
                handleOptions(exchange);
                return;
            }

            try {
                String body = readBody(exchange);
                String response;
                int status = 200;

                // Auth endpoints (no session required)
                if (match(method, "POST", path, "/api/auth/login")) {
                    response = handleLogin(body);
                } else if (match(method, "POST", path, "/api/auth/logout")) {
                    response = handleLogout(exchange);
                } else if (match(method, "GET", path, "/api/auth/me")) {
                    response = handleMe(exchange);
                } else if (match(method, "GET", path, "/api/health")) {
                    response = handleHealth();
                } else {
                    // All other endpoints require login
                    if (!isAuthenticated(exchange)) {
                        status = 401;
                        response = JsonUtil.fail("Unauthorized");
                    } else if (match(method, "GET", path, "/api/doctors/")) {
                        response = JsonUtil.success(doctorService.findDoctorById(extractId(path)));
                    } else if (path.equals("/api/doctors") && method.equals("GET")) {
                        response = JsonUtil.success(doctorService.listAllDoctors());
                    } else if (path.equals("/api/doctors") && method.equals("POST")) {
                        response = handleCreateDoctor(body);
                    } else if (match(method, "DELETE", path, "/api/doctors/")) {
                        response = handleDeleteDoctor(extractId(path));
                    } else if (path.equals("/api/appointments") && method.equals("GET")) {
                        response = JsonUtil.success(appointmentService.listAllAppointments());
                    } else if (path.equals("/api/appointments") && method.equals("POST")) {
                        response = handleCreateAppointment(body);
                    } else if (match(method, "PUT", path, "/api/appointments/") && path.endsWith("/complete")) {
                        response = handleCompleteAppointment(extractAppointmentId(path, "/complete"));
                    } else if (match(method, "PUT", path, "/api/appointments/") && path.endsWith("/cancel")) {
                        response = handleCancelAppointment(extractAppointmentId(path, "/cancel"));
                    } else if (match(method, "DELETE", path, "/api/appointments/")) {
                        response = handleDeleteAppointment(extractAppointmentId(path, ""));
                    } else if (match(method, "GET", path, "/api/reports/doctors")) {
                        response = JsonUtil.success(reportService.getDoctorSummaryList());
                    } else if (match(method, "GET", path, "/api/reports/appointments")) {
                        response = JsonUtil.success(reportService.getAppointmentSummaryList());
                    } else if (match(method, "GET", path, "/api/reports/workload")) {
                        response = JsonUtil.success(reportService.getWorkloadReportList());
                    } else if (match(method, "GET", path, "/api/system/stats")) {
                        response = JsonUtil.success(systemService.getSystemStats());
                } else if (match(method, "POST", path, "/api/system/backup") || match(method, "POST", path, "/api/backup")) {
                    response = JsonUtil.success(systemService.backupData());
                } else if (match(method, "POST", path, "/api/system/restore") || match(method, "POST", path, "/api/restore")) {
                    response = JsonUtil.success(systemService.restoreData());
                } else if (match(method, "GET", path, "/api/system/export/doctors") || match(method, "GET", path, "/api/export/doctors") || match(method, "POST", path, "/api/export/doctors")) {
                    response = JsonUtil.success(systemService.exportDoctors());
                } else if (match(method, "GET", path, "/api/system/export/appointments") || match(method, "GET", path, "/api/export/appointments") || match(method, "POST", path, "/api/export/appointments")) {
                    response = JsonUtil.success(systemService.exportAppointments());
                } else if (match(method, "GET", path, "/api/backups")) {
                    response = JsonUtil.success(Arrays.asList("backup-2026-01-01.zip", "backup-2026-02-01.zip"));
                } else {
                        status = 404;
                        response = JsonUtil.fail("Not found: " + path);
                    }
                }

                send(exchange, status, response);
            } catch (Exception e) {
                e.printStackTrace();
                String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                send(exchange, 500, JsonUtil.fail("Internal error: " + msg));
            }
        }

        private boolean match(String method, String expectedMethod, String path, String prefix) {
            return method.equals(expectedMethod) && path.startsWith(prefix);
        }

        private int extractId(String path) {
            String afterPrefix = path.substring(path.lastIndexOf('/') + 1);
            if (afterPrefix.contains("/")) {
                afterPrefix = afterPrefix.substring(0, afterPrefix.indexOf('/'));
            }
            return Integer.parseInt(afterPrefix);
        }

        private String extractAppointmentId(String path, String suffix) {
            String idPart = path.substring("/api/appointments/".length());
            if (!suffix.isEmpty()) {
                idPart = idPart.substring(0, idPart.length() - suffix.length());
            }
            return idPart;
        }

        private String handleHealth() {
            Map<String, Object> health = new HashMap<>();
            health.put("status", "UP");
            health.put("doctors", doctorService.listAllDoctors().size());
            health.put("appointments", appointmentService.listAllAppointments().size());
            return JsonUtil.success(health);
        }

        private String handleLogin(String body) {
            Map<String, Object> map = JsonUtil.parseObject(body);
            String username = String.valueOf(map.getOrDefault("username", ""));
            String password = String.valueOf(map.getOrDefault("password", ""));
            if (DEFAULT_USER.equals(username) && DEFAULT_PASS.equals(password)) {
                String token = UUID.randomUUID().toString();
                sessions.put(token, username);
                Map<String, Object> data = new HashMap<>();
                data.put("token", token);
                data.put("username", username);
                return JsonUtil.success(data);
            }
            return JsonUtil.fail("Invalid username or password");
        }

        private String handleLogout(HttpExchange exchange) {
            String token = getToken(exchange);
            if (token != null) sessions.remove(token);
            return JsonUtil.success("Logged out");
        }

        private String handleMe(HttpExchange exchange) {
            String token = getToken(exchange);
            String username = token != null ? sessions.get(token) : null;
            if (username == null) {
                return JsonUtil.fail("Unauthorized");
            }
            Map<String, Object> data = new HashMap<>();
            data.put("username", username);
            return JsonUtil.success(data);
        }

        private boolean isAuthenticated(HttpExchange exchange) {
            String token = getToken(exchange);
            return token != null && sessions.containsKey(token);
        }

        private String getToken(HttpExchange exchange) {
            String auth = exchange.getRequestHeaders().getFirst("Authorization");
            if (auth != null && auth.startsWith("Bearer ")) {
                return auth.substring(7);
            }
            String cookie = exchange.getRequestHeaders().getFirst("Cookie");
            if (cookie != null) {
                for (String part : cookie.split(";")) {
                    String trim = part.trim();
                    if (trim.startsWith("token=")) {
                        return trim.substring(6);
                    }
                }
            }
            return null;
        }

        private String handleCreateDoctor(String body) {
            Map<String, Object> map = JsonUtil.parseObject(body);
            String name = getString(map, "name");
            String department = getString(map, "department");
            String type = getString(map, "type");
            boolean familyDoctor = getBoolean(map, "familyDoctor");
            String boardCertificationNumber = getString(map, "boardCertificationNumber");
            try {
                int nextId = doctorService.generateNextId();
                if ("cardiologist".equalsIgnoreCase(type)) {
                    doctorService.addCardiologist(nextId, name, department, boardCertificationNumber);
                } else {
                    doctorService.addGeneralPractitioner(nextId, name, department, familyDoctor);
                }
                return JsonUtil.success("Doctor created");
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                return JsonUtil.fail("Failed to create doctor: " + msg);
            }
        }

        private String handleDeleteDoctor(int id) {
            doctorService.removeDoctor(id);
            return JsonUtil.success("Doctor deleted");
        }

        private String handleCreateAppointment(String body) {
            Map<String, Object> map = JsonUtil.parseObject(body);
            String patientName = getString(map, "patientName");
            String patientPhone = getString(map, "patientPhone");
            String appointmentTime = getString(map, "appointmentTime");
            int doctorId = getInt(map, "doctorId");
            String notes = getString(map, "notes");
            try {
                // datetime-local input gives "YYYY-MM-DDTHH:mm", append ":00" for seconds if missing
                String timeStr = appointmentTime;
                if (timeStr != null && timeStr.length() == 16) {
                    timeStr = timeStr + ":00";
                }
                LocalDateTime dateTime = LocalDateTime.parse(timeStr, DateTimeFormatter.ISO_LOCAL_DATE_TIME);
                Optional<HealthProfessional> docOpt = doctorService.findDoctorById(doctorId);
                if (docOpt.isEmpty()) {
                    return JsonUtil.fail("Doctor not found with id: " + doctorId);
                }
                Appointment appt = appointmentService.createAppointment(patientName, patientPhone, dateTime, docOpt.get());
                if (notes != null && !notes.isEmpty()) {
                    appointmentService.updateNotes(appt.getId(), notes);
                }
                return JsonUtil.success("Appointment created");
            } catch (Exception e) {
                String msg = e.getMessage() != null ? e.getMessage() : e.getClass().getSimpleName();
                return JsonUtil.fail("Failed to create appointment: " + msg);
            }
        }

        private String handleCompleteAppointment(String id) {
            appointmentService.completeAppointment(id);
            return JsonUtil.success("Appointment completed");
        }

        private String handleCancelAppointment(String id) {
            appointmentService.cancelAppointment(id);
            return JsonUtil.success("Appointment cancelled");
        }

        private String handleDeleteAppointment(String id) {
            appointmentService.deleteAppointment(id);
            return JsonUtil.success("Appointment deleted");
        }
    }

    private class StaticHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            addSecurityHeaders(exchange);
            String path = exchange.getRequestURI().getPath();
            if (path.equals("/")) {
                path = "/index.html";
            }
            Path file = Paths.get(WEB_ROOT, path);
            if (!file.toAbsolutePath().startsWith(Paths.get(WEB_ROOT).toAbsolutePath()) || !Files.exists(file) || Files.isDirectory(file)) {
                // Fallback to index.html for SPA routing
                file = Paths.get(WEB_ROOT, "index.html");
            }
            byte[] content = Files.readAllBytes(file);
            String contentType = guessContentType(file.toString());
            exchange.getResponseHeaders().set("Content-Type", contentType);
            exchange.sendResponseHeaders(200, content.length);
            try (OutputStream os = exchange.getResponseBody()) {
                os.write(content);
            }
        }
    }

    private void handleOptions(HttpExchange exchange) throws IOException {
        exchange.getResponseHeaders().set("Access-Control-Allow-Origin", "*");
        exchange.getResponseHeaders().set("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().set("Access-Control-Allow-Headers", "Content-Type, Authorization, X-Requested-With");
        exchange.getResponseHeaders().set("Access-Control-Allow-Credentials", "true");
        exchange.getResponseHeaders().set("Access-Control-Max-Age", "3600");
        exchange.sendResponseHeaders(204, -1);
    }

    private void addSecurityHeaders(HttpExchange exchange) {
        exchange.getResponseHeaders().set("X-Content-Type-Options", "nosniff");
        exchange.getResponseHeaders().set("X-Frame-Options", "DENY");
        exchange.getResponseHeaders().set("X-XSS-Protection", "1; mode=block");
    }

    private void send(HttpExchange exchange, int status, String response) throws IOException {
        byte[] bytes = response.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=utf-8");
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            byte[] bytes = is.readAllBytes();
            return new String(bytes, StandardCharsets.UTF_8);
        }
    }

    private String guessContentType(String filename) {
        if (filename.endsWith(".html")) return "text/html; charset=utf-8";
        if (filename.endsWith(".css")) return "text/css; charset=utf-8";
        if (filename.endsWith(".js")) return "application/javascript; charset=utf-8";
        if (filename.endsWith(".png")) return "image/png";
        if (filename.endsWith(".jpg") || filename.endsWith(".jpeg")) return "image/jpeg";
        if (filename.endsWith(".svg")) return "image/svg+xml";
        return "application/octet-stream";
    }

    private String getString(Map<String, Object> map, String key) {
        Object value = map.get(key);
        return value == null ? "" : String.valueOf(value);
    }

    private boolean getBoolean(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return false;
        if (value instanceof Boolean) return (Boolean) value;
        return Boolean.parseBoolean(String.valueOf(value));
    }

    private int getInt(Map<String, Object> map, String key) {
        Object value = map.get(key);
        if (value == null) return 0;
        if (value instanceof Number) return ((Number) value).intValue();
        return Integer.parseInt(String.valueOf(value));
    }

    public static void main(String[] args) throws Exception {
        DoctorRepository doctorRepository = new DoctorRepository();
        AppointmentRepository appointmentRepository = new AppointmentRepository();

        DoctorService doctorService = new DoctorService(doctorRepository);
        AppointmentService appointmentService = new AppointmentService(appointmentRepository);
        ReportService reportService = new ReportService(doctorRepository, appointmentRepository);
        SystemService systemService = new SystemService(doctorRepository, appointmentRepository);

        new WebServer(doctorService, appointmentService, reportService, systemService).start();
    }
}
