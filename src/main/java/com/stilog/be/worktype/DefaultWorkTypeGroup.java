package com.stilog.be.worktype;

import com.stilog.be.user.Job;
import java.util.List;

public record DefaultWorkTypeGroup(Job job, List<String> types) {
}
