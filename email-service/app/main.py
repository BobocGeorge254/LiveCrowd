from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, EmailStr
from email_sender import send_email

app = FastAPI()

class EmailRequest(BaseModel):
    to_email: EmailStr
    confirmation_link: str

@app.post("/send-confirmation")
def send_confirmation(req: EmailRequest):
    try:
        send_email(req.to_email, req.confirmation_link)
        return {"status": "success"}
    except Exception as e:
        raise HTTPException(status_code=500, detail=str(e))


#uvicorn app.main:app --host 0.0.0.0 --port 8001 --reload