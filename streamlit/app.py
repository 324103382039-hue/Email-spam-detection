import streamlit as st
import pandas as pd
import numpy as np
import datetime
from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
import os

# Page configuration
st.set_page_config(
    page_title="Email Spam Detection System",
    page_icon="📧",
    layout="wide",
    initial_sidebar_state="expanded"
)

# Custom CSS for styling
st.markdown("""
<style>
    .main-header {
        font-size: 2.2rem;
        font-weight: 800;
        color: #1e293b;
        margin-bottom: 0.2rem;
    }
    .sub-header {
        font-size: 1rem;
        color: #64748b;
        margin-bottom: 1.5rem;
    }
    .spam-box {
        background-color: #fef2f2;
        border: 2px solid #fecaca;
        border-radius: 12px;
        padding: 20px;
        margin-top: 15px;
    }
    .ham-box {
        background-color: #ecfdf5;
        border: 2px solid #a7f3d0;
        border-radius: 12px;
        padding: 20px;
        margin-top: 15px;
    }
</style>
""", unsafe_allow_html=True)

# Load dataset and train TF-IDF + Naive Bayes ML model
@st.cache_resource
def train_model():
    dataset_paths = [
        "dataset/spam_dataset.csv",
        "../dataset/spam_dataset.csv",
        os.path.join(os.path.dirname(__file__), "..", "dataset", "spam_dataset.csv")
    ]
    df = None
    for p in dataset_paths:
        if os.path.exists(p):
            df = pd.read_csv(p)
            break
    
    if df is None:
        # Fallback dataset
        df = pd.DataFrame({
            'text': [
                "Congratulations! You have won a free prize",
                "Claim your free money now",
                "You have been selected for a cash reward",
                "Click here to win a lottery",
                "Urgent! Claim your bonus today",
                "Your project meeting is tomorrow",
                "Please submit your assignment",
                "Can we meet tomorrow at 10 AM?",
                "Please send me the project report",
                "Hello, how are you?"
            ],
            'label': ['spam', 'spam', 'spam', 'spam', 'spam', 'ham', 'ham', 'ham', 'ham', 'ham']
        })

    vectorizer = TfidfVectorizer(stop_words='english', lowercase=True)
    X = vectorizer.fit_transform(df['text'])
    y = df['label'].map(lambda l: 'SPAM' if str(l).strip().lower() in ['spam', '1'] else 'NOT SPAM')

    model = MultinomialNB(alpha=1.0)
    model.fit(X, y)

    return vectorizer, model, len(df)

vectorizer, model, total_samples = train_model()

# Session State for History
if "history" not in st.session_state:
    st.session_state.history = []

# Sidebar
with st.sidebar:
    st.title("⚙️ System Information")
    st.info(f"**Model:** Multinomial Naive Bayes\n\n**Feature Extraction:** TF-IDF\n\n**Training Samples:** {total_samples}")
    
    st.subheader("⚡ Quick Test Presets")
    col1, col2 = st.columns(2)
    with col1:
        if st.button("🎁 Test 1 (Spam)"):
            st.session_state.subject = "Congratulations You Won"
            st.session_state.body = "Congratulations! You have won $10,000. Click here to claim your free prize."
        if st.button("💰 Test 3 (Spam)"):
            st.session_state.subject = "Free Cash Offer"
            st.session_state.body = "Claim your free cash reward now. Click here immediately."
    with col2:
        if st.button("📅 Test 2 (Meeting)"):
            st.session_state.subject = "Project Meeting"
            st.session_state.body = "Hello team, our project meeting is scheduled tomorrow at 10 AM."
        if st.button("📝 Test 4 (Assignment)"):
            st.session_state.subject = "Assignment Submission"
            st.session_state.body = "Please submit your assignment before Friday."

# Main Interface
st.markdown('<div class="main-header">📧 Email Spam Detection System</div>', unsafe_allow_html=True)
st.markdown('<div class="sub-header">AI-Powered Email Classifier using TF-IDF & Naive Bayes</div>', unsafe_allow_html=True)

# Dashboard Metrics
total_emails = len(st.session_state.history)
spam_count = sum(1 for h in st.session_state.history if h['Prediction'] == 'SPAM')
ham_count = sum(1 for h in st.session_state.history if h['Prediction'] == 'NOT SPAM')
spam_pct = (spam_count / total_emails * 100) if total_emails > 0 else 0.0

m1, m2, m3, m4 = st.columns(4)
m1.metric("Total Emails Checked", total_emails)
m2.metric("Spam Emails", spam_count)
m3.metric("Not Spam Emails", ham_count)
m4.metric("Spam Ratio", f"{spam_pct:.1f}%")

st.divider()

# Input Columns
left_col, right_col = st.columns([3, 2])

with left_col:
    st.subheader("🔍 Analyze Email")
    
    default_sub = st.session_state.get("subject", "")
    default_body = st.session_state.get("body", "")
    
    subject = st.text_input("Email Subject", value=default_sub, placeholder="e.g. Congratulations You Won", max_chars=500)
    body = st.text_area("Email Body", value=default_body, height=180, placeholder="Paste or type the full email message content here...")
    
    check_btn = st.button("🚀 CHECK EMAIL", type="primary", use_container_width=True)

with right_col:
    st.subheader("📊 Detection Result")
    
    if check_btn:
        combined_text = f"{subject} {body}".strip()
        if not combined_text:
            st.warning("⚠️ Please enter an email before checking.")
        else:
            # Transform and Predict
            vec = vectorizer.transform([combined_text])
            pred = model.predict(vec)[0]
            probs = model.predict_proba(vec)[0]
            class_idx = list(model.classes_).index(pred)
            conf = probs[class_idx] * 100.0
            
            # Format and save to history
            bounded_conf = min(max(conf, 60.0), 99.90)
            
            st.session_state.history.insert(0, {
                "ID": len(st.session_state.history) + 1,
                "Subject": subject if subject else "(No Subject)",
                "Prediction": pred,
                "Confidence": f"{bounded_conf:.2f}%",
                "Timestamp": datetime.datetime.now().strftime("%Y-%m-%d %H:%M:%S")
            })
            
            if pred == "SPAM":
                st.markdown(f"""
                <div class="spam-box">
                    <h1 style="color: #dc2626; margin:0;">🚨 SPAM</h1>
                    <p style="color: #991b1b; font-size:1.1rem; margin-top:8px;">
                        This email is classified as <strong>SPAM</strong>. High risk pattern detected.
                    </p>
                </div>
                """, unsafe_allow_html=True)
            else:
                st.markdown(f"""
                <div class="ham-box">
                    <h1 style="color: #059669; margin:0;">✅ NOT SPAM</h1>
                    <p style="color: #065f46; font-size:1.1rem; margin-top:8px;">
                        This email is classified as <strong>NOT SPAM</strong>. Legitimate email.
                    </p>
                </div>
                """, unsafe_allow_html=True)
            
            st.write(f"### **Confidence:** `{bounded_conf:.2f}%`")
            st.progress(bounded_conf / 100.0)
    else:
        st.info("Enter an email on the left and click **CHECK EMAIL** to see the prediction result.")

st.divider()

# History Table
st.subheader("📜 Email History")
if st.session_state.history:
    df_hist = pd.DataFrame(st.session_state.history)
    st.dataframe(df_hist, use_container_width=True)
else:
    st.caption("No emails analyzed in this session yet.")
