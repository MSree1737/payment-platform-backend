package com.paymentplatform.service;

import com.paymentplatform.dto.FraudScoreDTO;
import com.paymentplatform.entity.User;

public interface FraudAnalysisService {

    FraudScoreDTO analyzeUser(User user);
}