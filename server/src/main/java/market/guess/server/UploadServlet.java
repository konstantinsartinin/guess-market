package market.guess.server;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.Part;
import java.io.IOException;
import java.util.Locale;

/**
 * POST /api/upload, multipart with one file part. The logged-in user becomes the Market Maker of
 *
 * <p>The grading server forbids disk writes, and Tomcat spools any part larger than {@code
 * fileSizeThreshold} to a temp file (the default threshold is 0, i.e. always). Keeping the threshold
 * above the request limit holds every upload in memory.
 */
@WebServlet("/api/upload")
@MultipartConfig(
    maxFileSize = UploadServlet.MAX_BYTES,
    maxRequestSize = UploadServlet.MAX_BYTES + 64 * 1024,
    fileSizeThreshold = (int) UploadServlet.MAX_BYTES + 128 * 1024)
public final class UploadServlet extends HttpServlet {
  static final long MAX_BYTES = 1024 * 1024;

  @Override
  protected void doPost(HttpServletRequest req, HttpServletResponse res) throws IOException {
    var user = Sessions.currentUser(req);
    if (user == null) {
      Json.error(res, HttpServletResponse.SC_UNAUTHORIZED, "NOT_LOGGED_IN", "Please log in first.");
      return;
    }

    Part file;
    try {
      file =
          req.getParts().stream()
              .filter(p -> p.getSubmittedFileName() != null)
              .findFirst()
              .orElse(null);
    } catch (IllegalStateException e) {
      Json.error(
          res,
          HttpServletResponse.SC_REQUEST_ENTITY_TOO_LARGE,
          "FILE_TOO_LARGE",
          "The file is larger than " + MAX_BYTES / 1024 + " KB.");
      return;
    } catch (ServletException e) {
      Json.error(
          res, HttpServletResponse.SC_BAD_REQUEST, "NOT_MULTIPART", "Send the file as multipart.");
      return;
    }
    if (file == null) {
      Json.error(res, HttpServletResponse.SC_BAD_REQUEST, "NO_FILE", "No file was attached.");
      return;
    }
    var name = file.getSubmittedFileName();
    if (!name.toLowerCase(Locale.ROOT).endsWith(".xml")) {
      Json.error(
          res,
          HttpServletResponse.SC_BAD_REQUEST,
          "NOT_XML",
          "'" + name + "' is not an XML file. Choose a file whose name ends in .xml.");
      return;
    }

    var engine = ServerEngine.from(getServletContext());
    try (var in = file.getInputStream()) {
      var result = engine.uploads().load(in, name, user);
      if (!result.isSuccess()) {
        Json.error(res, HttpServletResponse.SC_BAD_REQUEST, result);
        return;
      }
      Json.send(res, HttpServletResponse.SC_OK, result.getData());
    }
  }
}
