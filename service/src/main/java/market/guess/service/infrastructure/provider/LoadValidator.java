package market.guess.service.infrastructure.provider;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import market.guess.api.ProblemDTO;

public final class LoadValidator {
  private final List<ProblemDTO> problems = new ArrayList<>();

  public void append(String code, String humanizedMessage, String location) {
    problems.add(new ProblemDTO(code, humanizedMessage, location));
  }

  public boolean isValid() {
    return problems.isEmpty();
  }

  public List<ProblemDTO> getIssues() {
    return Collections.unmodifiableList(problems);
  }
}
