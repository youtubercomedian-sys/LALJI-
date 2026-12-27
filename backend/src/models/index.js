const User = require("./User");
const Wallet = require("./Wallet");
const Transaction = require("./Transaction");
const { Task, TaskCompletion } = require("./Task");
const Withdrawal = require("./Withdrawal");
const {
  Referral,
  GameSession,
  QuizQuestion,
  RewardItem,
  RedeemRequest,
  OtpChallenge,
  FraudAlert,
  AuditLog,
} = require("./Auxiliary");

module.exports = {
  User,
  Wallet,
  Transaction,
  Task,
  TaskCompletion,
  Withdrawal,
  Referral,
  GameSession,
  QuizQuestion,
  RewardItem,
  RedeemRequest,
  OtpChallenge,
  FraudAlert,
  AuditLog,
};
