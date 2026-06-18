package com.campusshare.utils;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Hardcoded academic structure for Diploma K Scheme – Maharashtra MSBTE.
 * Contains all branches, semesters (1-6), and subjects.
 */
public class AcademicData {

    // ─── Branches ───────────────────────────────────────────────────────────────
    public static final String BRANCH_COMPUTER    = "Computer Engineering";
    public static final String BRANCH_MECHANICAL  = "Mechanical Engineering";
    public static final String BRANCH_ELECTRICAL  = "Electrical Engineering";
    public static final String BRANCH_CIVIL       = "Civil Engineering";

    public static List<String> getBranches() {
        return Arrays.asList(
                BRANCH_COMPUTER,
                BRANCH_MECHANICAL,
                BRANCH_ELECTRICAL,
                BRANCH_CIVIL
        );
    }

    // ─── Semesters (1 to 6 as per MSBTE Diploma) ────────────────────────────────
    public static List<String> getSemesters() {
        List<String> sems = new ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            sems.add("Semester " + i);
        }
        return sems;
    }

    // ─── Subjects by Branch → Semester ──────────────────────────────────────────
    private static final Map<String, Map<String, List<String>>> subjectMap = new HashMap<>();

    static {
        buildComputerEngineering();
        buildMechanicalEngineering();
        buildElectricalEngineering();
        buildCivilEngineering();
    }

    // ── Computer Engineering ────────────────────────────────────────────────────
    private static void buildComputerEngineering() {
        Map<String, List<String>> sems = new HashMap<>();

        sems.put("Semester 1", Arrays.asList(
                "Basic Mathematics",
                "Applied Physics",
                "Applied Chemistry",
                "Communication Skills",
                "Engineering Graphics",
                "Basic Electrical Engineering"
        ));
        sems.put("Semester 2", Arrays.asList(
                "Applied Mathematics",
                "Basic Electronics",
                "Programming in C",
                "Digital Techniques",
                "Environmental Studies",
                "Workshop Practice"
        ));
        sems.put("Semester 3", Arrays.asList(
                "Data Structures (Theory)",
                "Data Structures (Practical)",
                "Computer Graphics",
                "Database Management System",
                "Microprocessor",
                "Professional Communication"
        ));
        sems.put("Semester 4", Arrays.asList(
                "Java Programming (Theory)",
                "Java Programming (Practical)",
                "Operating System",
                "Computer Networks",
                "Software Engineering",
                "GUI Application Development"
        ));
        sems.put("Semester 5", Arrays.asList(
                "Web Development",
                "Advanced Java / Android Development",
                "Python Programming",
                "Cyber Security",
                "Cloud Computing",
                "Mini Project"
        ));
        sems.put("Semester 6", Arrays.asList(
                "Artificial Intelligence",
                "Data Analytics",
                "Mobile Application Development",
                "Internet of Things",
                "Project Work",
                "Industrial Training"
        ));

        subjectMap.put(BRANCH_COMPUTER, sems);
    }

    // ── Mechanical Engineering ──────────────────────────────────────────────────
    private static void buildMechanicalEngineering() {
        Map<String, List<String>> sems = new HashMap<>();

        sems.put("Semester 1", Arrays.asList(
                "Basic Mathematics",
                "Applied Physics",
                "Engineering Graphics",
                "Workshop Practice",
                "Communication Skills"
        ));
        sems.put("Semester 2", Arrays.asList(
                "Applied Mathematics",
                "Basic Electrical Engineering",
                "Engineering Mechanics",
                "Material Science",
                "Thermal Engineering"
        ));
        sems.put("Semester 3", Arrays.asList(
                "Strength of Materials",
                "Manufacturing Process",
                "Fluid Mechanics",
                "Machine Drawing",
                "Metrology & Quality Control"
        ));
        sems.put("Semester 4", Arrays.asList(
                "Theory of Machines",
                "CNC Machines",
                "Heat Transfer",
                "Hydraulics & Pneumatics",
                "CAD"
        ));
        sems.put("Semester 5", Arrays.asList(
                "Industrial Engineering",
                "Automobile Engineering",
                "Refrigeration & Air Conditioning",
                "Mechatronics",
                "Mini Project"
        ));
        sems.put("Semester 6", Arrays.asList(
                "Production Planning & Control",
                "Advanced Manufacturing",
                "Industrial Management",
                "Project Work",
                "Industrial Training"
        ));

        subjectMap.put(BRANCH_MECHANICAL, sems);
    }

    // ── Electrical Engineering ──────────────────────────────────────────────────
    private static void buildElectricalEngineering() {
        Map<String, List<String>> sems = new HashMap<>();

        sems.put("Semester 1", Arrays.asList(
                "Basic Mathematics",
                "Applied Physics",
                "Basic Electrical Engineering",
                "Engineering Graphics",
                "Communication Skills"
        ));
        sems.put("Semester 2", Arrays.asList(
                "Applied Mathematics",
                "Electronic Devices",
                "Electrical Circuits",
                "Electrical Workshop",
                "Environmental Studies"
        ));
        sems.put("Semester 3", Arrays.asList(
                "Electrical Machines I",
                "Power Electronics",
                "Network Analysis",
                "Measurements & Instrumentation",
                "Control Systems"
        ));
        sems.put("Semester 4", Arrays.asList(
                "Electrical Machines II",
                "Power Systems",
                "Switchgear & Protection",
                "Microcontroller",
                "Industrial Electronics"
        ));
        sems.put("Semester 5", Arrays.asList(
                "Renewable Energy Systems",
                "Utilization of Electrical Energy",
                "PLC & Automation",
                "Industrial Drives",
                "Mini Project"
        ));
        sems.put("Semester 6", Arrays.asList(
                "High Voltage Engineering",
                "Smart Grid Technology",
                "Electrical Estimation",
                "Project Work",
                "Industrial Training"
        ));

        subjectMap.put(BRANCH_ELECTRICAL, sems);
    }

    // ── Civil Engineering ───────────────────────────────────────────────────────
    private static void buildCivilEngineering() {
        Map<String, List<String>> sems = new HashMap<>();

        sems.put("Semester 1", Arrays.asList(
                "Basic Mathematics",
                "Applied Physics",
                "Engineering Graphics",
                "Communication Skills",
                "Basic Civil Engineering"
        ));
        sems.put("Semester 2", Arrays.asList(
                "Applied Mathematics",
                "Building Materials",
                "Engineering Mechanics",
                "Surveying I",
                "Environmental Studies"
        ));
        sems.put("Semester 3", Arrays.asList(
                "Structural Engineering",
                "Surveying II",
                "Concrete Technology",
                "Fluid Mechanics",
                "Geotechnical Engineering"
        ));
        sems.put("Semester 4", Arrays.asList(
                "Design of Structures",
                "Construction Technology",
                "Irrigation Engineering",
                "Environmental Engineering",
                "Transportation Engineering"
        ));
        sems.put("Semester 5", Arrays.asList(
                "Advanced Construction Techniques",
                "Estimation & Costing",
                "Steel Structures",
                "Project Management",
                "Mini Project"
        ));
        sems.put("Semester 6", Arrays.asList(
                "Urban Planning",
                "Earthquake Engineering",
                "Water Resource Engineering",
                "Project Work",
                "Industrial Training"
        ));

        subjectMap.put(BRANCH_CIVIL, sems);
    }

    /**
     * Returns list of subjects for a given branch and semester.
     */
    public static List<String> getSubjects(String branch, String semester) {
        Map<String, List<String>> semMap = subjectMap.get(branch);
        if (semMap == null) return new ArrayList<>();
        List<String> subjects = semMap.get(semester);
        return subjects != null ? subjects : new ArrayList<>();
    }

    // ─── Categories ──────────────────────────────────────────────────────────────
    public static final String CAT_NOTES          = "Notes";
    public static final String CAT_MICRO_PROJECT  = "Micro Project";
    public static final String CAT_PRACTICAL      = "Practical";
    public static final String CAT_QUESTION_PAPER = "Question Paper";
    public static final String CAT_ASSIGNMENT     = "Assignment";

    public static List<String> getCategories() {
        return Arrays.asList(
                CAT_NOTES,
                CAT_MICRO_PROJECT,
                CAT_PRACTICAL,
                CAT_QUESTION_PAPER,
                CAT_ASSIGNMENT
        );
    }

    public static List<String> getCategoriesWithAll() {
        List<String> cats = new ArrayList<>();
        cats.add("All");
        cats.addAll(getCategories());
        return cats;
    }

    /**
     * Returns a color resource id for a given category tag.
     */
    public static int getCategoryColor(String category) {
        switch (category) {
            case CAT_NOTES:          return 0xFF2196F3; // Blue
            case CAT_MICRO_PROJECT:  return 0xFF9C27B0; // Purple
            case CAT_PRACTICAL:      return 0xFF4CAF50; // Green
            case CAT_QUESTION_PAPER: return 0xFFFF5722; // Deep Orange
            case CAT_ASSIGNMENT:     return 0xFFFF9800; // Orange
            default:                 return 0xFF607D8B; // Blue Grey
        }
    }
}
