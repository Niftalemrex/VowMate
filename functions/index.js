const functions = require("firebase-functions");
const sgMail = require("@sendgrid/mail");

sgMail.setApiKey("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");  // <-- Paste your actual SendGrid API key here

exports.sendEmail = functions.https.onCall(async (data, context) => {
  const { emails, subject, message } = data;

  if (!emails || !subject || !message) {
    throw new functions.https.HttpsError(
      "invalid-argument",
      "Missing email(s), subject or message"
    );
  }

  const msg = {
    to: emails, // array of emails
    from: "Niftalemrex@gmail.com", // Your verified SendGrid sender email
    subject: subject,
    text: message,
    html: `<p>${message}</p>`,
  };

  try {
    await sgMail.sendMultiple(msg);  // send to multiple recipients
    return { success: true, message: "Emails sent successfully!" };
  } catch (error) {
    console.error(error);
    throw new functions.https.HttpsError("internal", error.message);
  }
});
