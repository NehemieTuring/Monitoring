package com.monitoring.services;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.monitoring.model.Task;
import com.monitoring.model.Objective;
import com.monitoring.model.Session;
import com.monitoring.dao.TaskDAO;
import com.monitoring.dao.ObjectiveDAO;
import com.monitoring.dao.SessionDAO;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.util.List;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ExportService {

    private static final TaskDAO taskDAO = new TaskDAO();
    private static final ObjectiveDAO objectiveDAO = new ObjectiveDAO();
    private static final SessionDAO sessionDAO = new SessionDAO();

    private static class PDFContext {
        PDDocument doc;
        PDPage currentPage;
        PDPageContentStream contentStream;
        float y;
        float margin = 50;
        float width = 512;

        public PDFContext(PDDocument doc) throws IOException {
            this.doc = doc;
            addNewPage();
        }

        public void addNewPage() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
            currentPage = new PDPage();
            doc.addPage(currentPage);
            contentStream = new PDPageContentStream(doc, currentPage);
            y = 750;
        }

        public void checkPage(float offset) throws IOException {
            if (y - offset < 50) {
                addNewPage();
            }
        }

        public void close() throws IOException {
            if (contentStream != null) {
                contentStream.close();
            }
        }
    }

    public static void exportTasksToJson(List<Task> tasks, String filePath) {
        Gson gson = new GsonBuilder().setPrettyPrinting().create();
        try (Writer writer = new FileWriter(filePath)) {
            gson.toJson(tasks, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void importTasksFromJson(String filePath, TaskDAO taskDAO) {
        Gson gson = new Gson();
        try (Reader reader = new FileReader(filePath)) {
            Type listType = new TypeToken<List<Task>>(){}.getType();
            List<Task> tasks = gson.fromJson(reader, listType);
            for (Task task : tasks) {
                task.setId(0);
                taskDAO.insertTask(task);
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void exportTasksToPDF(List<Task> unusedTasks, String filePath) {
        try (PDDocument document = new PDDocument()) {
            PDFContext ctx = new PDFContext(document);
            
            java.awt.Color primaryColor = new java.awt.Color(33, 150, 243);
            java.awt.Color sectionBgColor = new java.awt.Color(232, 245, 255);

            // --- Header ---
            ctx.contentStream.setNonStrokingColor(primaryColor);
            ctx.contentStream.addRect(0, 715, 612, 80); // Lowered and fixed height
            ctx.contentStream.fill();

            ctx.contentStream.beginText();
            ctx.contentStream.setFont(PDType1Font.HELVETICA_BOLD, 20);
            ctx.contentStream.setNonStrokingColor(java.awt.Color.WHITE);
            ctx.contentStream.newLineAtOffset(50, 755);
            ctx.contentStream.showText("RAPPORT DÉTAILLÉ D'ACTIVITÉ");
            ctx.contentStream.endText();

            ctx.contentStream.beginText();
            ctx.contentStream.setFont(PDType1Font.HELVETICA, 10);
            ctx.contentStream.newLineAtOffset(50, 735);
            ctx.contentStream.showText("Généré le " + java.time.LocalDate.now() + " | Groupement par Objectifs et Sessions");
            ctx.contentStream.endText();

            // --- Stats Summary ---
            List<Task> allRawTasks = taskDAO.getAllTasks();
            long total = allRawTasks.size();
            long done = allRawTasks.stream().filter(t -> "DONE".equals(t.getStatus())).count();
            
            ctx.y = 680;
            ctx.contentStream.beginText();
            ctx.contentStream.setFont(PDType1Font.HELVETICA_BOLD, 11);
            ctx.contentStream.setNonStrokingColor(java.awt.Color.DARK_GRAY);
            ctx.contentStream.newLineAtOffset(50, ctx.y);
            ctx.contentStream.showText(String.format("Statistiques globales : %d tâches au total | %d terminées (%d%%)", 
                    total, done, (total > 0 ? (done * 100 / total) : 0)));
            ctx.contentStream.endText();

            ctx.y -= 40;
            Set<Integer> handledTaskIds = new HashSet<>();

            // 1. OBJECTIFS
            List<Objective> objectives = objectiveDAO.getAllObjectives();
            for (Objective obj : objectives) {
                List<Task> objTasks = taskDAO.getTasksByObjective(obj.getId());
                if (!objTasks.isEmpty()) {
                    drawSectionHeader(ctx, "OBJECTIF : " + obj.getTitle(), sectionBgColor);
                    for (Task t : objTasks) {
                        drawTaskRow(ctx, t);
                        handledTaskIds.add(t.getId());
                    }
                    ctx.y -= 15;
                }
            }

            // 2. SESSIONS
            List<Session> sessions = sessionDAO.getAllSessions();
            for (Session sess : sessions) {
                List<Task> sessTasks = taskDAO.getTasksBySession(sess.getId());
                List<Task> remaining = new ArrayList<>();
                for (Task t : sessTasks) {
                    if (!handledTaskIds.contains(t.getId())) {
                        remaining.add(t);
                    }
                }

                if (!remaining.isEmpty()) {
                    drawSectionHeader(ctx, "SESSION : " + sess.getName(), sectionBgColor);
                    for (Task t : remaining) {
                        drawTaskRow(ctx, t);
                        handledTaskIds.add(t.getId());
                    }
                    ctx.y -= 15;
                }
            }

            // 3. INDÉPENDANTES
            List<Task> allTasks = taskDAO.getAllTasks();
            List<Task> isolated = new ArrayList<>();
            for (Task t : allTasks) {
                if (!handledTaskIds.contains(t.getId())) {
                    isolated.add(t);
                }
            }

            if (!isolated.isEmpty()) {
                drawSectionHeader(ctx, "TÂCHES INDÉPENDANTES", sectionBgColor);
                for (Task t : isolated) {
                    drawTaskRow(ctx, t);
                }
            }

            ctx.close();
            document.save(filePath);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private static void drawSectionHeader(PDFContext ctx, String title, java.awt.Color bg) throws IOException {
        ctx.checkPage(40);
        ctx.contentStream.setNonStrokingColor(bg);
        ctx.contentStream.addRect(ctx.margin, ctx.y - 10, ctx.width, 20);
        ctx.contentStream.fill();
        
        ctx.contentStream.beginText();
        ctx.contentStream.setFont(PDType1Font.HELVETICA_BOLD, 11);
        ctx.contentStream.setNonStrokingColor(java.awt.Color.DARK_GRAY);
        ctx.contentStream.newLineAtOffset(ctx.margin + 5, ctx.y - 5);
        ctx.contentStream.showText(title);
        ctx.contentStream.endText();
        ctx.y -= 25;
    }

    private static void drawTaskRow(PDFContext ctx, Task t) throws IOException {
        ctx.checkPage(25);
        ctx.contentStream.beginText();
        ctx.contentStream.setFont(PDType1Font.HELVETICA, 10);
        ctx.contentStream.setNonStrokingColor(java.awt.Color.BLACK);
        ctx.contentStream.newLineAtOffset(ctx.margin + 20, ctx.y - 5);
        
        String bullet = "• ";
        String status = "[" + t.getStatus() + "] ";
        String title = t.getTitle();
        if (title.length() > 50) title = title.substring(0, 47) + "...";
        
        ctx.contentStream.showText(bullet + status + title);
        
        ctx.contentStream.newLineAtOffset(ctx.width - 150, 0);
        ctx.contentStream.showText("Urgence: " + t.getUrgency() + " | " + (t.getDurationReal()/60) + "m");
        
        ctx.contentStream.endText();
        
        ctx.contentStream.setStrokingColor(new java.awt.Color(230, 230, 230));
        ctx.contentStream.moveTo(ctx.margin + 20, ctx.y - 10);
        ctx.contentStream.lineTo(ctx.margin + ctx.width, ctx.y - 10);
        ctx.contentStream.stroke();
        
        ctx.y -= 18;
    }


    // CSV methods remain unchanged
    public static void exportTasksToCsv(List<Task> tasks, String filePath) {
        try (Writer writer = new FileWriter(filePath)) {
            writer.write("ID,Title,Description,Importance,Urgency,DurationEst,DurationReal,DueDate,Status,CreatedAt\n");
            for (Task t : tasks) {
                writer.write(String.format("%d,\"%s\",\"%s\",%d,%d,%d,%d,\"%s\",\"%s\",\"%s\"\n",
                        t.getId(),
                        t.getTitle().replace("\"", "\"\""),
                        t.getDescription().replace("\"", "\"\""),
                        t.getImportance(),
                        t.getUrgency(),
                        t.getDurationEst(),
                        t.getDurationReal(),
                        t.getDueDate(),
                        t.getStatus(),
                        t.getCreatedAt()));
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public static void importTasksFromCsv(String filePath, TaskDAO taskDAO) {
        try (java.io.BufferedReader reader = new java.io.BufferedReader(new FileReader(filePath))) {
            String line = reader.readLine();
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
                if (parts.length >= 10) {
                    Task task = new Task();
                    task.setTitle(parts[1].replace("\"", ""));
                    task.setDescription(parts[2].replace("\"", ""));
                    task.setImportance(Integer.parseInt(parts[3]));
                    task.setUrgency(Integer.parseInt(parts[4]));
                    task.setDurationEst(Integer.parseInt(parts[5]));
                    task.setDurationReal(Integer.parseInt(parts[6]));
                    task.setDueDate(parts[7].replace("\"", ""));
                    task.setStatus(parts[8].replace("\"", ""));
                    task.setCreatedAt(parts[9].replace("\"", ""));
                    taskDAO.insertTask(task);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
