// PatientDAO.java
package Main;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PatientDAO {

    public static List<Patient> listAll(String filter, String search) {
        List<Patient> list = new ArrayList<>();
        String sql = "SELECT * FROM patients WHERE 1=1";
        if (filter != null && !filter.isEmpty()) {
            sql += " AND sex = ?";
        }
        if (search != null && !search.isEmpty()) {
            sql += " AND (name LIKE ? OR patient_id LIKE ?)";
        }
        sql += " ORDER BY patient_id DESC";
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement(sql)) {
            int i = 1;
            if (filter != null && !filter.isEmpty()) {
                ps.setString(i++, filter);
            }
            if (search != null && !search.isEmpty()) {
                ps.setString(i++, "%" + search + "%");
                ps.setString(i++, "%" + search + "%");
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return list;
    }

    public static Patient findById(int id) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("SELECT * FROM patients WHERE patient_id = ?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static boolean save(Patient p) {
        try (Connection c = DBConnection.getConnection()) {
            if (p.patientId > 0) {
                String sql = "UPDATE patients SET name=?, sex=?, date_of_birth=?, contact_number=?, email=?, address=?, blood_type=?, allergies=?, existing_conditions=?, emergency_contact=?, date_registered=?, registered_by=?, profile_picture=? WHERE patient_id=?";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    int i = 1;
                    ps.setString(i++, p.name);
                    ps.setString(i++, p.sex);
                    ps.setString(i++, p.dateOfBirth);
                    ps.setString(i++, p.contactNumber);
                    ps.setString(i++, p.email);
                    ps.setString(i++, p.address);
                    ps.setString(i++, p.bloodType);
                    ps.setString(i++, p.allergies);
                    ps.setString(i++, p.existingConditions);
                    ps.setString(i++, p.emergencyContact);
                    ps.setString(i++, p.dateRegistered);
                    ps.setString(i++, p.registeredBy);
                    ps.setString(i++, p.profilePicture);
                    ps.setInt(i++, p.patientId);
                    ps.executeUpdate();
                }
            } else {
                String sql = "INSERT INTO patients (name, sex, date_of_birth, contact_number, email, address, blood_type, allergies, existing_conditions, emergency_contact, date_registered, registered_by, profile_picture) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?)";
                try (PreparedStatement ps = c.prepareStatement(sql)) {
                    int i = 1;
                    ps.setString(i++, p.name);
                    ps.setString(i++, p.sex);
                    ps.setString(i++, p.dateOfBirth);
                    ps.setString(i++, p.contactNumber);
                    ps.setString(i++, p.email);
                    ps.setString(i++, p.address);
                    ps.setString(i++, p.bloodType);
                    ps.setString(i++, p.allergies);
                    ps.setString(i++, p.existingConditions);
                    ps.setString(i++, p.emergencyContact);
                    ps.setString(i++, p.dateRegistered);
                    ps.setString(i++, p.registeredBy);
                    ps.setString(i++, p.profilePicture);
                    ps.executeUpdate();
                }
            }
            ActivityLogDAO.log(Session.getCurrentUser() != null ? Session.getCurrentUser().username : "system", p.patientId > 0 ? "Updated" : "Added", "patients", p.patientId, "Patient saved/updated.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean delete(int id) {
        try (Connection c = DBConnection.getConnection(); PreparedStatement ps = c.prepareStatement("DELETE FROM patients WHERE patient_id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
            ActivityLogDAO.log(Session.getCurrentUser() != null ? Session.getCurrentUser().username : "system", "Deleted", "patients", id, "Patient deleted.");
            return true;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    private static Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.patientId = rs.getInt("patient_id");
        p.name = safeGetString(rs, "name");
        p.sex = safeGetString(rs, "sex");
        p.dateOfBirth = safeGetString(rs, "date_of_birth");
        p.contactNumber = safeGetString(rs, "contact_number");
        p.email = safeGetString(rs, "email");
        p.address = safeGetString(rs, "address");
        p.bloodType = safeGetString(rs, "blood_type");
        p.allergies = safeGetString(rs, "allergies");
        p.existingConditions = safeGetString(rs, "existing_conditions");
        p.emergencyContact = safeGetString(rs, "emergency_contact");
        p.dateRegistered = safeGetString(rs, "date_registered");
        p.registeredBy = safeGetString(rs, "registered_by");
        p.profilePicture = safeGetString(rs, "profile_picture");
        return p;
    }

    private static String safeGetString(ResultSet rs, String col) {
        try {
            return rs.getString(col);
        } catch (SQLException ex) {
            return null;
        }
    }
}
