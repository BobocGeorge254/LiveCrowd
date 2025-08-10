package com.livecrowd.user_service.validation;

import jakarta.validation.GroupSequence;

@GroupSequence({ValidationGroups.BasicChecks.class, ValidationGroups.AdvancedChecks.class})
public interface ValidationOrder {}

