package com.getsocialmcp.models;

import java.util.List;
import java.util.Optional;

/** Your posting settings. */
public final class Settings extends ApiObject {
  private String timezone;
  private String locale;
  private LatePolicy latePolicy;
  private LinkedinThreads linkedinThreads;
  private List<Network> defaultNetworks;
  private ApprovalMode approvalMode;

  private Settings() {}

  /** e.g. Europe/London */
  public String getTimezone() {
    return timezone;
  }

  public String getLocale() {
    return locale;
  }

  /** How late a delayed post may still go out. */
  public LatePolicy getLatePolicy() {
    return latePolicy;
  }

  public LinkedinThreads getLinkedinThreads() {
    return linkedinThreads;
  }

  /** Where posts go when no network is named. Empty Optional (null in the API): every connected account. */
  public Optional<List<Network>> getDefaultNetworks() {
    return Optional.ofNullable(defaultNetworks == null ? null : list(defaultNetworks));
  }

  public ApprovalMode getApprovalMode() {
    return approvalMode;
  }
}
