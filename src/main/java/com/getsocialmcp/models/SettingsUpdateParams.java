package com.getsocialmcp.models;

import java.util.Arrays;
import java.util.List;

/** Changes to your posting settings. Only what you set changes. */
public final class SettingsUpdateParams extends Params {
  private SettingsUpdateParams() {}

  public static Builder builder() {
    return new Builder();
  }

  public static final class Builder {
    private final SettingsUpdateParams p = new SettingsUpdateParams();

    private Builder() {}

    /** e.g. Europe/Berlin */
    public Builder timezone(String timezone) {
      p.values.put("timezone", timezone);
      return this;
    }

    public Builder locale(String locale) {
      p.values.put("locale", locale);
      return this;
    }

    public Builder latePolicy(LatePolicy latePolicy) {
      p.values.put("latePolicy", latePolicy.value());
      return this;
    }

    public Builder linkedinThreads(LinkedinThreads linkedinThreads) {
      p.values.put("linkedinThreads", linkedinThreads.value());
      return this;
    }

    /** Where posts go when no network is named. */
    public Builder defaultNetworks(Network... networks) {
      return defaultNetworks(Arrays.asList(networks));
    }

    /** Where posts go when no network is named. */
    public Builder defaultNetworks(List<Network> networks) {
      p.values.put("defaultNetworks", wire(networks));
      return this;
    }

    /** Posts with no network named go to every connected account. */
    public Builder defaultNetworksAll() {
      p.values.put("defaultNetworks", null);
      return this;
    }

    public Builder approvalMode(ApprovalMode approvalMode) {
      p.values.put("approvalMode", approvalMode.value());
      return this;
    }

    public SettingsUpdateParams build() {
      SettingsUpdateParams out = new SettingsUpdateParams();
      out.values.putAll(p.values);
      return out;
    }
  }
}
