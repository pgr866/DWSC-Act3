package sampleproject.service;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Comparator;

import javax.ws.rs.GET;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.PathParam;
import javax.ws.rs.Produces;
import javax.ws.rs.Consumes;
import javax.ws.rs.core.Response;
import sampleproject.domain.User;
import sampleproject.domain.Users;

@Path("/users")
public class UserService {
	@GET
	@Produces({ "application/json", "application/xml" })
	public Response getUsers() {
		Users users = this.getUsersFromDB();
		return Response.status(200).entity(users).build();
	}

	@Path("xml")
	@GET
	@Produces("application/xml")
	public Response getUsersXML() {
		Users users = this.getUsersFromDB();
		return Response.status(200).entity(users).build();
	}

	@Path("json")
	@GET
	@Produces("application/json")
	public Response getUsersJSON() {
		Users users = this.getUsersFromDB();
		return Response.status(200).entity(users).build();
	}

	@Path("{username}")
	@GET
	@Produces("application/json")
	public Response getExampleUser(@PathParam("username") String username) {
		User user = this.getUserFromDB(username);
		if (user != null) {
			return Response.status(200).entity(user).build();
		} else {
			return Response.status(400).build();
		}
	}
	
	@POST
	@Consumes("application/json")
	public Response createUser(User newUser) {
		boolean existsUsername = this.getUserFromDB(newUser.getUsername()) != null;
		boolean existsDni = this.checkDniExists(newUser.getDni());
		if (existsUsername) {
			return Response.status(409).entity("Error: El nombre de usuario ya está registrado.").build();
		}
		if (existsDni) {
			return Response.status(409).entity("Error: El DNI ya está registrado.").build();
		}
		Connection conn = this.connect2DB();
		try {
			String sql = "INSERT INTO sampleusers (username, password, dni, name, surnames, age) VALUES (?, ?, ?, ?, ?, ?)";
			java.sql.PreparedStatement ps = conn.prepareStatement(sql);
			ps.setString(1, newUser.getUsername());
			ps.setString(2, newUser.getPassword());
			ps.setString(3, newUser.getDni());
			ps.setString(4, newUser.getName());
			ps.setString(5, newUser.getSurnames());
			ps.setInt(6, newUser.getAge());
			ps.executeUpdate();
			ps.close();
			conn.close();
			return Response.status(201).entity(newUser).build();
		} catch (SQLException e) {
			return Response.status(500).entity("Error interno al insertar el usuario.").build();
		}
	}

	private boolean checkDniExists(String dni) {
		boolean exists = false;
		Connection conn = this.connect2DB();
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("SELECT dni FROM sampleusers WHERE dni = '" + dni + "'");
			if (rs.next()) {
				exists = true;
			}
			rs.close();
			st.close();
			conn.close();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return exists;
	}

	private Connection connect2DB() {
		Connection conn = null;
		try {
			Class.forName("org.postgresql.Driver");
			String url = "jdbc:postgresql://localhost:5432/dwsc";
			conn = DriverManager.getConnection(url, "estudiante", "estudiante");
		} catch (ClassNotFoundException e) {
			e.printStackTrace();
		} catch (SQLException e) {
			e.printStackTrace();
		}
		return conn;
	}

	private Users getUsersFromDB() {
		Users users = new Users();
		// Connect to database
		Connection conn = this.connect2DB();
		// Query the users and add them to the list
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("SELECT * FROM sampleusers ORDER BY age");
			while (rs.next()) {
				User user = new User();
				user.setUsername(rs.getString("username"));
				user.setPassword(rs.getString("password"));
				user.setDni(rs.getString("dni"));
				user.setName(rs.getString("name"));
				user.setSurnames(rs.getString("surnames"));
				user.setAge(rs.getInt("age"));
				users.add(user);
			}
			users.sort(Comparator.comparing(User::getUsername, String.CASE_INSENSITIVE_ORDER));
			rs.close();
			st.close();
			conn.close();
		} catch (SQLException e) {
			System.err.println("[UserService - getUsersFromDB] SQLException while querying the users");
			System.err.println(e.getMessage());
		}
		return users;
	}

	private User getUserFromDB(String username) {
		User user = null;
		// Connect to database
		Connection conn = this.connect2DB();
		// Query the user
		try {
			Statement st = conn.createStatement();
			ResultSet rs = st.executeQuery("SELECT * FROM sampleusers WHERE username = '" + username + "'");
			if (rs.next()) {
				user = new User();
				user.setUsername(rs.getString("username"));
				user.setPassword(rs.getString("password"));
				user.setDni(rs.getString("dni"));
				user.setName(rs.getString("name"));
				user.setSurnames(rs.getString("surnames"));
				user.setAge(rs.getInt("age"));
			}
			rs.close();
			st.close();
			conn.close();
		} catch (SQLException e) {
			System.err.println("[UserService - getUserFromDB] SQLException while querying a user");
			System.err.println(e.getMessage());
		}
		return user;
	}
}
