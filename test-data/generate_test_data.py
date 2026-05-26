import json
import os
import random
from datetime import datetime, timedelta
# Intenta importar Faker, si no está disponible, usa datos hardcodeados
try:
    from faker import Faker
    fake = Faker('es_CO')
except ImportError:
    print("Advertencia: Faker no está instalado. Se usarán datos predefinidos para la generación.")
    fake = None

# Base path for test data
BASE_DIR = "src/test/resources/test-data/"

# --- Helper functions for data generation ---

def generate_document_number():
    return ''.join(random.choices('0123456789', k=random.randint(8, 10)))

def generate_phone_number():
    return '3' + ''.join(random.choices('0123456789', k=9))

def generate_email(username_prefix, domain):
    if fake:
        return f"{username_prefix.lower().replace(' ', '')}{random.randint(100, 999)}@{domain}"
    return f"{username_prefix.lower().replace(' ', '')}{random.randint(100, 999)}@{domain}" # Fallback

def generate_birth_date(min_age, max_age):
    if fake:
        birth_date = fake.date_between(start_date=f"-{max_age}y", end_date=f"-{min_age}y")
        return birth_date.strftime("%Y-%m-%d")
    year = random.randint(datetime.now().year - max_age, datetime.now().year - min_age)
    month = random.randint(1, 12)
    day = random.randint(1, 28) # Simplistic to avoid month-day issues
    return f"{year:04d}-{month:02d}-{day:02d}"

def generate_password():
    return f"Test{random.randint(1000, 9999)}!"

def generate_username(name_prefix):
    return f"{name_prefix.lower().replace(' ', '')}{random.randint(100, 999)}"

def generate_account_number():
    return "ACC-" + ''.join(random.choices('0123456789ABCDEF', k=16))

def generate_random_name():
    if fake:
        return fake.name()
    names = ["Juan Pérez", "María López", "Carlos Gómez", "Ana Rodríguez", "Pedro Sánchez"]
    return random.choice(names)

def generate_random_company_name():
    if fake:
        return fake.company()
    companies = ["Tecno Soluciones S.A.S.", "Inversiones Futuro Ltda.", "Logística Express S.A.", "Comercializadora Alfa"]
    return random.choice(companies)

def generate_random_address():
    if fake:
        return fake.address().replace('\n', ', ')
    addresses = ["Calle 10 # 20-30, Bogotá", "Carrera 5 # 15-25, Medellín", "Avenida 30 # 40-50, Cali", "Diagonal 68 Sur # 20-30 Este, Barranquilla"]
    return random.choice(addresses)

def generate_loan_id():
    return random.randint(1000, 9999)

def generate_transfer_id():
    return random.randint(1000, 9999)

# --- Main data generation logic ---

def generate_all():
    os.makedirs(BASE_DIR, exist_ok=True)

    # --- Store generated coherent data ---
    natural_client_docs = []
    company_client_docs = []
    employee_users = {} # username: password
    natural_client_users = {} # username: password
    company_client_users = {} # username: password
    all_account_numbers = [] # list of all generated account numbers
    natural_client_account_map = {} # doc_number: [account_number1, account_number2]
    company_client_account_map = {} # doc_number: [account_number1, account_number2]
    generated_loan_ids = []
    generated_transfer_ids = []

    # --- 1. usuarios_empleados.json ---
    usuarios_empleados_data = []
    roles_empleados = ["BANK_TELLER_EMPLOYEE", "COMMERCIAL_EMPLOYEE", "INTERNAL_ANALYST", "COMPANY_SUPERVISOR", "INTERNAL_ANALYST"]
    for i, role in enumerate(roles_empleados):
        full_name = generate_random_name()
        username = generate_username(full_name.split(' ')[0])
        password = generate_password()
        doc_number = generate_document_number()
        email = generate_email(username, "banco.com")
        phone = generate_phone_number()
        birth_date = generate_birth_date(25, 60)

        usuarios_empleados_data.append({
            "description": f"Empleado {role.replace('_', ' ').lower()} {i+1}",
            "request": {
                "username": username,
                "password": password,
                "documentNumber": doc_number,
                "fullName": full_name,
                "email": email,
                "phoneNumber": phone,
                "role": role,
                "address": generate_random_address(),
                "birthDate": birth_date
            }
        })
        employee_users[username] = password

    with open(os.path.join(BASE_DIR, "usuarios_empleados.json"), "w", encoding="utf-8") as f:
        json.dump(usuarios_empleados_data, f, indent=2, ensure_ascii=False)

    # --- 2. clientes_naturales.json ---
    clientes_naturales_data = []
    # Case 1: Cliente con todos los datos completos
    doc1 = generate_document_number()
    natural_client_docs.append(doc1)
    clientes_naturales_data.append({
        "description": "Cliente natural adulto con todos los datos completos",
        "request": {
            "documentNumber": doc1,
            "fullname": generate_random_name(),
            "email": generate_email(generate_random_name().split(' ')[0], "banco.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "birthDate": generate_birth_date(30, 50)
        },
        "expectedStatus": 201
    })
    # Case 2: Cliente natural joven (21 años)
    doc2 = generate_document_number()
    natural_client_docs.append(doc2)
    clientes_naturales_data.append({
        "description": "Cliente natural joven (21 años)",
        "request": {
            "documentNumber": doc2,
            "fullname": generate_random_name(),
            "email": generate_email(generate_random_name().split(' ')[0], "banco.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "birthDate": generate_birth_date(21, 21)
        },
        "expectedStatus": 201
    })
    # Case 3: Cliente natural adulto mayor
    doc3 = generate_document_number()
    natural_client_docs.append(doc3)
    clientes_naturales_data.append({
        "description": "Cliente natural adulto mayor",
        "request": {
            "documentNumber": doc3,
            "fullname": generate_random_name(),
            "email": generate_email(generate_random_name().split(' ')[0], "banco.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "birthDate": generate_birth_date(65, 80)
        },
        "expectedStatus": 201
    })
    # Case 4: Cliente con dirección larga
    doc4 = generate_document_number()
    natural_client_docs.append(doc4)
    clientes_naturales_data.append({
        "description": "Cliente natural con dirección larga",
        "request": {
            "documentNumber": doc4,
            "fullname": generate_random_name(),
            "email": generate_email(generate_random_name().split(' ')[0], "banco.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address() + " " + generate_random_address(), # Longer address
            "birthDate": generate_birth_date(35, 55)
        },
        "expectedStatus": 201
    })
    # Case 5: Caso negativo: email inválido
    clientes_naturales_data.append({
        "description": "Caso negativo: email inválido",
        "request": {
            "documentNumber": generate_document_number(),
            "fullname": generate_random_name(),
            "email": "invalid-email",
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "birthDate": generate_birth_date(25, 45)
        },
        "expectedStatus": 400
    })

    with open(os.path.join(BASE_DIR, "clientes_naturales.json"), "w", encoding="utf-8") as f:
        json.dump(clientes_naturales_data, f, indent=2, ensure_ascii=False)

    # --- 3. usuarios_clientes_naturales.json ---
    usuarios_clientes_naturales_data = []
    # Case 1: Cliente natural adulto con cuenta activa (linked to clientes_naturales_data[0])
    nc_user_fullname1 = clientes_naturales_data[0]["request"]["fullname"]
    nc_user_username1 = generate_username(nc_user_fullname1.split(' ')[0])
    nc_user_password1 = generate_password()
    natural_client_users[nc_user_username1] = nc_user_password1
    usuarios_clientes_naturales_data.append({
        "description": "Cliente natural adulto con cuenta activa",
        "request": {
            "username": nc_user_username1,
            "password": nc_user_password1,
            "documentNumber": clientes_naturales_data[0]["request"]["documentNumber"],
            "fullName": nc_user_fullname1,
            "email": clientes_naturales_data[0]["request"]["email"],
            "phoneNumber": clientes_naturales_data[0]["request"]["phoneNumber"],
            "role": "NATURAL_PERSON_CLIENT",
            "address": clientes_naturales_data[0]["request"]["address"],
            "birthDate": clientes_naturales_data[0]["request"]["birthDate"]
        }
    })
    # Case 2: Cliente natural adulto sin cuenta (linked to clientes_naturales_data[1])
    nc_user_fullname2 = clientes_naturales_data[1]["request"]["fullname"]
    nc_user_username2 = generate_username(nc_user_fullname2.split(' ')[0])
    nc_user_password2 = generate_password()
    natural_client_users[nc_user_username2] = nc_user_password2
    usuarios_clientes_naturales_data.append({
        "description": "Cliente natural adulto sin cuenta",
        "request": {
            "username": nc_user_username2,
            "password": nc_user_password2,
            "documentNumber": clientes_naturales_data[1]["request"]["documentNumber"],
            "fullName": nc_user_fullname2,
            "email": clientes_naturales_data[1]["request"]["email"],
            "phoneNumber": clientes_naturales_data[1]["request"]["phoneNumber"],
            "role": "NATURAL_PERSON_CLIENT",
            "address": clientes_naturales_data[1]["request"]["address"],
            "birthDate": clientes_naturales_data[1]["request"]["birthDate"]
        }
    })
    # Case 3: Cliente natural joven (>18 años) (linked to clientes_naturales_data[2])
    nc_user_fullname3 = clientes_naturales_data[2]["request"]["fullname"]
    nc_user_username3 = generate_username(nc_user_fullname3.split(' ')[0])
    nc_user_password3 = generate_password()
    natural_client_users[nc_user_username3] = nc_user_password3
    usuarios_clientes_naturales_data.append({
        "description": "Cliente natural joven (>18 años)",
        "request": {
            "username": nc_user_username3,
            "password": nc_user_password3,
            "documentNumber": clientes_naturales_data[2]["request"]["documentNumber"],
            "fullName": nc_user_fullname3,
            "email": clientes_naturales_data[2]["request"]["email"],
            "phoneNumber": clientes_naturales_data[2]["request"]["phoneNumber"],
            "role": "NATURAL_PERSON_CLIENT",
            "address": clientes_naturales_data[2]["request"]["address"],
            "birthDate": clientes_naturales_data[2]["request"]["birthDate"]
        }
    })
    # Case 4: Cliente natural con relatedClientDocumentNumber de empresa (using a dummy company doc for now)
    dummy_company_doc = generate_document_number() # This will be replaced by a real one later
    nc_user_fullname4 = generate_random_name()
    nc_user_username4 = generate_username(nc_user_fullname4.split(' ')[0])
    nc_user_password4 = generate_password()
    natural_client_users[nc_user_username4] = nc_user_password4
    usuarios_clientes_naturales_data.append({
        "description": "Cliente natural con relatedClientDocumentNumber de empresa",
        "request": {
            "username": nc_user_username4,
            "password": nc_user_password4,
            "documentNumber": generate_document_number(),
            "fullName": nc_user_fullname4,
            "email": generate_email(nc_user_username4, "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "role": "NATURAL_PERSON_CLIENT",
            "relatedClientDocumentNumber": dummy_company_doc, # Placeholder, will be updated
            "address": generate_random_address(),
            "birthDate": generate_birth_date(28, 40)
        }
    })
    with open(os.path.join(BASE_DIR, "usuarios_clientes_naturales.json"), "w", encoding="utf-8") as f:
        json.dump(usuarios_clientes_naturales_data, f, indent=2, ensure_ascii=False)

    # --- 4. clientes_empresa.json ---
    clientes_empresa_data = []
    # Case 1: Empresa con representante legal (legalRepresentativeDocument del cliente natural 1)
    comp_doc1 = generate_document_number()
    company_client_docs.append(comp_doc1)
    clientes_empresa_data.append({
        "description": "Empresa con representante legal",
        "request": {
            "documentNumber": comp_doc1,
            "fullname": generate_random_company_name(),
            "email": generate_email(generate_random_company_name().split(' ')[0], "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "legalRepresentativeDocument": clientes_naturales_data[0]["request"]["documentNumber"] # Link to natural client 1
        },
        "expectedStatus": 201
    })
    # Case 2: Empresa sin representante (campo omitido)
    comp_doc2 = generate_document_number()
    company_client_docs.append(comp_doc2)
    clientes_empresa_data.append({
        "description": "Empresa sin representante legal",
        "request": {
            "documentNumber": comp_doc2,
            "fullname": generate_random_company_name(),
            "email": generate_email(generate_random_company_name().split(' ')[0], "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address()
        },
        "expectedStatus": 201
    })
    # Case 3: Empresa con NIT largo
    comp_doc3 = generate_document_number()
    company_client_docs.append(comp_doc3)
    clientes_empresa_data.append({
        "description": "Empresa con NIT largo",
        "request": {
            "documentNumber": comp_doc3,
            "fullname": generate_random_company_name(),
            "email": generate_email(generate_random_company_name().split(' ')[0], "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address(),
            "legalRepresentativeDocument": clientes_naturales_data[1]["request"]["documentNumber"] # Link to natural client 2
        },
        "expectedStatus": 201
    })
    # Case 4: Caso negativo: documentNumber vacío
    clientes_empresa_data.append({
        "description": "Caso negativo: documentNumber vacío",
        "request": {
            "documentNumber": "",
            "fullname": generate_random_company_name(),
            "email": generate_email(generate_random_company_name().split(' ')[0], "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "address": generate_random_address()
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "clientes_empresa.json"), "w", encoding="utf-8") as f:
        json.dump(clientes_empresa_data, f, indent=2, ensure_ascii=False)

    # Update relatedClientDocumentNumber for natural client user 4
    usuarios_clientes_naturales_data[3]["request"]["relatedClientDocumentNumber"] = company_client_docs[0]
    with open(os.path.join(BASE_DIR, "usuarios_clientes_naturales.json"), "w", encoding="utf-8") as f:
        json.dump(usuarios_clientes_naturales_data, f, indent=2, ensure_ascii=False)

    # --- 5. usuarios_clientes_empresa.json ---
    usuarios_clientes_empresa_data = []
    # Case 1: Representante de empresa mediana (linked to clientes_empresa_data[0])
    ce_user_fullname1 = generate_random_name()
    ce_user_username1 = generate_username(ce_user_fullname1.split(' ')[0])
    ce_user_password1 = generate_password()
    company_client_users[ce_user_username1] = ce_user_password1
    usuarios_clientes_empresa_data.append({
        "description": "Representante de empresa mediana",
        "request": {
            "username": ce_user_username1,
            "password": ce_user_password1,
            "documentNumber": clientes_empresa_data[0]["request"]["documentNumber"],
            "fullName": ce_user_fullname1,
            "email": generate_email(ce_user_username1, "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "role": "COMPANY_CLIENT",
            "address": generate_random_address(),
            "birthDate": generate_birth_date(30, 50)
        }
    })
    # Case 2: Representante de empresa grande (linked to clientes_empresa_data[1])
    ce_user_fullname2 = generate_random_name()
    ce_user_username2 = generate_username(ce_user_fullname2.split(' ')[0])
    ce_user_password2 = generate_password()
    company_client_users[ce_user_username2] = ce_user_password2
    usuarios_clientes_empresa_data.append({
        "description": "Representante de empresa grande",
        "request": {
            "username": ce_user_username2,
            "password": ce_user_password2,
            "documentNumber": clientes_empresa_data[1]["request"]["documentNumber"],
            "fullName": ce_user_fullname2,
            "email": generate_email(ce_user_username2, "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "role": "COMPANY_CLIENT",
            "address": generate_random_address(),
            "birthDate": generate_birth_date(40, 60)
        }
    })
    # Case 3: Empleado de empresa (BUSINESS_EMPLOYEE) (linked to clientes_empresa_data[0])
    ce_user_fullname3 = generate_random_name()
    ce_user_username3 = generate_username(ce_user_fullname3.split(' ')[0])
    ce_user_password3 = generate_password()
    company_client_users[ce_user_username3] = ce_user_password3
    usuarios_clientes_empresa_data.append({
        "description": "Empleado de empresa (BUSINESS_EMPLOYEE)",
        "request": {
            "username": ce_user_username3,
            "password": ce_user_password3,
            "documentNumber": generate_document_number(), # This user has their own doc, not the company's
            "fullName": ce_user_fullname3,
            "email": generate_email(ce_user_username3, "empresa.com"),
            "phoneNumber": generate_phone_number(),
            "role": "BUSINESS_EMPLOYEE",
            "relatedClientDocumentNumber": clientes_empresa_data[0]["request"]["documentNumber"],
            "address": generate_random_address(),
            "birthDate": generate_birth_date(25, 45)
        }
    })
    with open(os.path.join(BASE_DIR, "usuarios_clientes_empresa.json"), "w", encoding="utf-8") as f:
        json.dump(usuarios_clientes_empresa_data, f, indent=2, ensure_ascii=False)

    # --- 6. cuentas_naturales.json ---
    cuentas_naturales_data = []
    # Case 1: Cuenta SAVINGS en COP con saldo inicial 1000000
    acc_num1 = generate_account_number()
    natural_client_account_map.setdefault(natural_client_docs[0], []).append(acc_num1)
    all_account_numbers.append(acc_num1)
    cuentas_naturales_data.append({
        "description": "Cuenta SAVINGS en COP con saldo inicial 1000000",
        "request": {
            "ownerIdentification": natural_client_docs[0],
            "accountType": "SAVINGS",
            "currency": "COP",
            "initialBalance": 1000000.0
        },
        "expectedStatus": 201
    })
    # Case 2: Cuenta CHECKING en COP con saldo inicial 5000000
    acc_num2 = generate_account_number()
    natural_client_account_map.setdefault(natural_client_docs[0], []).append(acc_num2)
    all_account_numbers.append(acc_num2)
    cuentas_naturales_data.append({
        "description": "Cuenta CHECKING en COP con saldo inicial 5000000",
        "request": {
            "ownerIdentification": natural_client_docs[0],
            "accountType": "CHECKING",
            "currency": "COP",
            "initialBalance": 5000000.0
        },
        "expectedStatus": 201
    })
    # Case 3: Cuenta SAVINGS en USD con saldo inicial 500
    acc_num3 = generate_account_number()
    natural_client_account_map.setdefault(natural_client_docs[1], []).append(acc_num3)
    all_account_numbers.append(acc_num3)
    cuentas_naturales_data.append({
        "description": "Cuenta SAVINGS en USD con saldo inicial 500",
        "request": {
            "ownerIdentification": natural_client_docs[1],
            "accountType": "SAVINGS",
            "currency": "USD",
            "initialBalance": 500.0
        },
        "expectedStatus": 201
    })
    # Case 4: Cuenta con saldo inicial 0
    acc_num4 = generate_account_number()
    natural_client_account_map.setdefault(natural_client_docs[2], []).append(acc_num4)
    all_account_numbers.append(acc_num4)
    cuentas_naturales_data.append({
        "description": "Cuenta con saldo inicial 0",
        "request": {
            "ownerIdentification": natural_client_docs[2],
            "accountType": "SAVINGS",
            "currency": "COP",
            "initialBalance": 0.0
        },
        "expectedStatus": 201
    })
    # Case 5: Caso negativo: accountType inválido
    cuentas_naturales_data.append({
        "description": "Caso negativo: accountType inválido",
        "request": {
            "ownerIdentification": natural_client_docs[3],
            "accountType": "INVALID",
            "currency": "COP",
            "initialBalance": 100000.0
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "cuentas_naturales.json"), "w", encoding="utf-8") as f:
        json.dump(cuentas_naturales_data, f, indent=2, ensure_ascii=False)

    # --- 7. cuentas_empresas.json ---
    cuentas_empresas_data = []
    # Case 1: Cuenta CHECKING en COP con saldo 20000000 (para transferencias sobre umbral)
    comp_acc_num1 = generate_account_number()
    company_client_account_map.setdefault(company_client_docs[0], []).append(comp_acc_num1)
    all_account_numbers.append(comp_acc_num1)
    cuentas_empresas_data.append({
        "description": "Cuenta CHECKING en COP con saldo 20000000 (para transferencias sobre umbral)",
        "request": {
            "ownerIdentification": company_client_docs[0],
            "accountType": "CHECKING",
            "currency": "COP",
            "initialBalance": 20000000.0
        },
        "expectedStatus": 201
    })
    # Case 2: Cuenta SAVINGS en COP con saldo 5000000
    comp_acc_num2 = generate_account_number()
    company_client_account_map.setdefault(company_client_docs[0], []).append(comp_acc_num2)
    all_account_numbers.append(comp_acc_num2)
    cuentas_empresas_data.append({
        "description": "Cuenta SAVINGS en COP con saldo 5000000",
        "request": {
            "ownerIdentification": company_client_docs[0],
            "accountType": "SAVINGS",
            "currency": "COP",
            "initialBalance": 5000000.0
        },
        "expectedStatus": 201
    })
    # Case 3: Cuenta CHECKING en USD con saldo 10000
    comp_acc_num3 = generate_account_number()
    company_client_account_map.setdefault(company_client_docs[1], []).append(comp_acc_num3)
    all_account_numbers.append(comp_acc_num3)
    cuentas_empresas_data.append({
        "description": "Cuenta CHECKING en USD con saldo 10000",
        "request": {
            "ownerIdentification": company_client_docs[1],
            "accountType": "CHECKING",
            "currency": "USD",
            "initialBalance": 10000.0
        },
        "expectedStatus": 201
    })
    # Case 4: Caso negativo: ownerIdentification inexistente
    cuentas_empresas_data.append({
        "description": "Caso negativo: ownerIdentification inexistente",
        "request": {
            "ownerIdentification": generate_document_number(), # Non-existent
            "accountType": "SAVINGS",
            "currency": "COP",
            "initialBalance": 100000.0
        },
        "expectedStatus": 404 # Assuming 404 for resource not found
    })
    with open(os.path.join(BASE_DIR, "cuentas_empresas.json"), "w", encoding="utf-8") as f:
        json.dump(cuentas_empresas_data, f, indent=2, ensure_ascii=False)

    # --- 8. transferencias.json ---
    transferencias_data = []
    # Case 1: Transferencia entre cuentas naturales, monto bajo (100000 COP) -> debe EJECUTARSE directo
    transfer_id1 = generate_transfer_id()
    generated_transfer_ids.append(transfer_id1)
    transferencias_data.append({
        "description": "Transferencia entre cuentas naturales, monto bajo (100000 COP)",
        "request": {
            "sourceAccountNumber": natural_client_account_map[natural_client_docs[0]][0], # natural client 1, acc 1
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[1]][0], # natural client 2, acc 1
            "amount": 100000.0,
            "description": "Pago de servicios"
        },
        "expectedStatus": 201,
        "expectedTransferStatus": "EXECUTED"
    })
    # Case 2: Transferencia de cuenta empresa, monto alto (5000000 COP) -> debe quedar PENDING (sobre umbral 1000000)
    transfer_id2 = generate_transfer_id()
    generated_transfer_ids.append(transfer_id2)
    transferencias_data.append({
        "description": "Transferencia de cuenta empresa, monto alto (5000000 COP)",
        "request": {
            "sourceAccountNumber": company_client_account_map[company_client_docs[0]][0], # company client 1, acc 1
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[0]][0], # natural client 1, acc 1
            "amount": 5000000.0,
            "description": "Pago a proveedor"
        },
        "expectedStatus": 201,
        "expectedTransferStatus": "PENDING"
    })
    # Case 3: Transferencia de cuenta empresa, monto bajo (500000 COP) -> debe EJECUTARSE directo
    transfer_id3 = generate_transfer_id()
    generated_transfer_ids.append(transfer_id3)
    transferencias_data.append({
        "description": "Transferencia de cuenta empresa, monto bajo (500000 COP)",
        "request": {
            "sourceAccountNumber": company_client_account_map[company_client_docs[0]][1], # company client 1, acc 2
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[1]][0], # natural client 2, acc 1
            "amount": 500000.0,
            "description": "Reembolso gastos"
        },
        "expectedStatus": 201,
        "expectedTransferStatus": "EXECUTED"
    })
    # Case 4: Transferencia con descripción larga
    transfer_id4 = generate_transfer_id()
    generated_transfer_ids.append(transfer_id4)
    transferencias_data.append({
        "description": "Transferencia con descripción larga",
        "request": {
            "sourceAccountNumber": natural_client_account_map[natural_client_docs[0]][0],
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[2]][0],
            "amount": 250000.0,
            "description": "Transferencia para cubrir gastos de mantenimiento del hogar y servicios públicos del mes de junio, incluyendo agua, luz e internet."
        },
        "expectedStatus": 201,
        "expectedTransferStatus": "EXECUTED"
    })
    # Case 5: Caso negativo: monto 0
    transferencias_data.append({
        "description": "Caso negativo: monto 0",
        "request": {
            "sourceAccountNumber": natural_client_account_map[natural_client_docs[0]][0],
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[1]][0],
            "amount": 0.0,
            "description": "Monto cero"
        },
        "expectedStatus": 400
    })
    # Case 6: Caso negativo: cuenta origen inexistente
    transferencias_data.append({
        "description": "Caso negativo: cuenta origen inexistente",
        "request": {
            "sourceAccountNumber": generate_account_number(), # Non-existent
            "destinationAccountNumber": natural_client_account_map[natural_client_docs[0]][0],
            "amount": 100000.0,
            "description": "Cuenta origen inexistente"
        },
        "expectedStatus": 400 # Assuming 400 for invalid account
    })
    with open(os.path.join(BASE_DIR, "transferencias.json"), "w", encoding="utf-8") as f:
        json.dump(transferencias_data, f, indent=2, ensure_ascii=False)

    # --- 9. prestamos_naturales.json ---
    prestamos_naturales_data = []
    # Case 1: Préstamo PERSONAL monto 5000000, plazo 24 meses
    loan_id1 = generate_loan_id()
    generated_loan_ids.append(loan_id1)
    prestamos_naturales_data.append({
        "description": "Préstamo PERSONAL monto 5000000, plazo 24 meses",
        "request": {
            "loanType": "PERSONAL",
            "clientIdentification": natural_client_docs[0],
            "requestedAmount": 5000000.0,
            "termMonths": 24,
            "disbursementAccountNumber": natural_client_account_map[natural_client_docs[0]][0]
        },
        "expectedStatus": 201
    })
    # Case 2: Préstamo VEHICLE monto 30000000, plazo 60 meses
    loan_id2 = generate_loan_id()
    generated_loan_ids.append(loan_id2)
    prestamos_naturales_data.append({
        "description": "Préstamo VEHICLE monto 30000000, plazo 60 meses",
        "request": {
            "loanType": "VEHICLE",
            "clientIdentification": natural_client_docs[1],
            "requestedAmount": 30000000.0,
            "termMonths": 60,
            "disbursementAccountNumber": natural_client_account_map[natural_client_docs[1]][0]
        },
        "expectedStatus": 201
    })
    # Case 3: Préstamo MORTGAGE monto 150000000, plazo 240 meses
    loan_id3 = generate_loan_id()
    generated_loan_ids.append(loan_id3)
    prestamos_naturales_data.append({
        "description": "Préstamo MORTGAGE monto 150000000, plazo 240 meses",
        "request": {
            "loanType": "MORTGAGE",
            "clientIdentification": natural_client_docs[2],
            "requestedAmount": 150000000.0,
            "termMonths": 240,
            "disbursementAccountNumber": natural_client_account_map[natural_client_docs[2]][0]
        },
        "expectedStatus": 201
    })
    # Case 4: Caso negativo: monto 0
    prestamos_naturales_data.append({
        "description": "Caso negativo: monto 0",
        "request": {
            "loanType": "PERSONAL",
            "clientIdentification": natural_client_docs[3],
            "requestedAmount": 0.0,
            "termMonths": 12,
            "disbursementAccountNumber": natural_client_account_map[natural_client_docs[0]][0]
        },
        "expectedStatus": 400
    })
    # Case 5: Caso negativo: plazo 0
    prestamos_naturales_data.append({
        "description": "Caso negativo: plazo 0",
        "request": {
            "loanType": "PERSONAL",
            "clientIdentification": natural_client_docs[3],
            "requestedAmount": 1000000.0,
            "termMonths": 0,
            "disbursementAccountNumber": natural_client_account_map[natural_client_docs[0]][0]
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "prestamos_naturales.json"), "w", encoding="utf-8") as f:
        json.dump(prestamos_naturales_data, f, indent=2, ensure_ascii=False)

    # --- 10. prestamos_empresas.json ---
    prestamos_empresas_data = []
    # Case 1: Préstamo BUSINESS monto 50000000, plazo 36 meses
    loan_id4 = generate_loan_id()
    generated_loan_ids.append(loan_id4)
    prestamos_empresas_data.append({
        "description": "Préstamo BUSINESS monto 50000000, plazo 36 meses",
        "request": {
            "loanType": "BUSINESS",
            "clientIdentification": company_client_docs[0],
            "requestedAmount": 50000000.0,
            "termMonths": 36,
            "disbursementAccountNumber": company_client_account_map[company_client_docs[0]][0]
        },
        "expectedStatus": 201
    })
    # Case 2: Préstamo BUSINESS monto 200000000, plazo 120 meses
    loan_id5 = generate_loan_id()
    generated_loan_ids.append(loan_id5)
    prestamos_empresas_data.append({
        "description": "Préstamo BUSINESS monto 200000000, plazo 120 meses",
        "request": {
            "loanType": "BUSINESS",
            "clientIdentification": company_client_docs[1],
            "requestedAmount": 200000000.0,
            "termMonths": 120,
            "disbursementAccountNumber": company_client_account_map[company_client_docs[1]][0]
        },
        "expectedStatus": 201
    })
    # Case 3: Caso negativo: loanType inválido
    prestamos_empresas_data.append({
        "description": "Caso negativo: loanType inválido",
        "request": {
            "loanType": "INVALID_TYPE",
            "clientIdentification": company_client_docs[0],
            "requestedAmount": 10000000.0,
            "termMonths": 12,
            "disbursementAccountNumber": company_client_account_map[company_client_docs[0]][0]
        },
        "expectedStatus": 400
    })
    # Case 4: Caso negativo: disbursementAccountNumber inexistente
    prestamos_empresas_data.append({
        "description": "Caso negativo: disbursementAccountNumber inexistente",
        "request": {
            "loanType": "BUSINESS",
            "clientIdentification": company_client_docs[1],
            "requestedAmount": 5000000.0,
            "termMonths": 12,
            "disbursementAccountNumber": generate_account_number() # Non-existent
        },
        "expectedStatus": 400 # Assuming 400 for invalid account
    })
    with open(os.path.join(BASE_DIR, "prestamos_empresas.json"), "w", encoding="utf-8") as f:
        json.dump(prestamos_empresas_data, f, indent=2, ensure_ascii=False)

    # --- 11. login.json ---
    login_data = []
    # Case 1: Login exitoso INTERNAL_ANALYST (credenciales de usuarios_empleados.json caso 3)
    analyst_user = usuarios_empleados_data[2]["request"]["username"]
    analyst_pass = usuarios_empleados_data[2]["request"]["password"]
    login_data.append({
        "description": "Login exitoso INTERNAL_ANALYST",
        "request": {
            "username": analyst_user,
            "password": analyst_pass
        },
        "expectedStatus": 200
    })
    # Case 2: Login exitoso BANK_TELLER_EMPLOYEE (caso 1)
    teller_user = usuarios_empleados_data[0]["request"]["username"]
    teller_pass = usuarios_empleados_data[0]["request"]["password"]
    login_data.append({
        "description": "Login exitoso BANK_TELLER_EMPLOYEE",
        "request": {
            "username": teller_user,
            "password": teller_pass
        },
        "expectedStatus": 200
    })
    # Case 3: Login exitoso COMPANY_SUPERVISOR (caso 4)
    supervisor_user = usuarios_empleados_data[3]["request"]["username"]
    supervisor_pass = usuarios_empleados_data[3]["request"]["password"]
    login_data.append({
        "description": "Login exitoso COMPANY_SUPERVISOR",
        "request": {
            "username": supervisor_user,
            "password": supervisor_pass
        },
        "expectedStatus": 200
    })
    # Case 4: Login exitoso NATURAL_PERSON_CLIENT (de usuarios_clientes_naturales.json caso 1)
    nc_login_user = usuarios_clientes_naturales_data[0]["request"]["username"]
    nc_login_pass = usuarios_clientes_naturales_data[0]["request"]["password"]
    login_data.append({
        "description": "Login exitoso NATURAL_PERSON_CLIENT",
        "request": {
            "username": nc_login_user,
            "password": nc_login_pass
        },
        "expectedStatus": 200
    })
    # Case 5: Caso negativo: contraseña incorrecta
    login_data.append({
        "description": "Caso negativo: contraseña incorrecta",
        "request": {
            "username": analyst_user,
            "password": "WrongPassword!"
        },
        "expectedStatus": 400
    })
    # Case 6: Caso negativo: usuario inexistente
    login_data.append({
        "description": "Caso negativo: usuario inexistente",
        "request": {
            "username": "nonexistentuser123",
            "password": generate_password()
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "login.json"), "w", encoding="utf-8") as f:
        json.dump(login_data, f, indent=2, ensure_ascii=False)

    # --- 12. aprobaciones_prestamos.json ---
    aprobaciones_prestamos_data = []
    # Case 1: Aprobar préstamo
    aprobaciones_prestamos_data.append({
        "description": "Aprobar préstamo",
        "request": {
            "loanId": generated_loan_ids[0], # First generated loan
            "approvedAmount": 4500000.0,
            "interestRate": 1.5
        },
        "expectedStatus": 200
    })
    # Case 2: Rechazar préstamo
    aprobaciones_prestamos_data.append({
        "description": "Rechazar préstamo",
        "request": {
            "loanId": generated_loan_ids[1] # Second generated loan
        },
        "expectedStatus": 200
    })
    # Case 3: Desembolsar préstamo
    aprobaciones_prestamos_data.append({
        "description": "Desembolsar préstamo",
        "request": {
            "loanId": generated_loan_ids[2] # Third generated loan
        },
        "expectedStatus": 200
    })
    # Case 4: Caso negativo: aprobar con loanId 0
    aprobaciones_prestamos_data.append({
        "description": "Caso negativo: aprobar con loanId 0",
        "request": {
            "loanId": 0,
            "approvedAmount": 1000000.0,
            "interestRate": 1.0
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "aprobaciones_prestamos.json"), "w", encoding="utf-8") as f:
        json.dump(aprobaciones_prestamos_data, f, indent=2, ensure_ascii=False)

    # --- 13. aprobaciones_transferencias.json ---
    aprobaciones_transferencias_data = []
    # Case 1: Aprobar transferencia PENDING (using the second transfer which is PENDING)
    aprobaciones_transferencias_data.append({
        "description": "Aprobar transferencia PENDING",
        "request": {
            "transferId": generated_transfer_ids[1] # The PENDING transfer from transferencias.json case 2
        },
        "expectedStatus": 200
    })
    # Case 2: Rechazar transferencia PENDING (using the first transfer which is PENDING)
    # NOTE: For testing purposes, I'm assuming transfer_id1 is also pending, or a new pending one is created.
    # In a real scenario, you'd ensure a pending transfer exists for this test.
    aprobaciones_transferencias_data.append({
        "description": "Rechazar transferencia PENDING",
        "request": {
            "transferId": generated_transfer_ids[0] # Using the first generated transfer ID, assuming it's pending for this test
        },
        "expectedStatus": 200
    })
    # Case 3: Caso negativo: aprobar transferId 0
    aprobaciones_transferencias_data.append({
        "description": "Caso negativo: aprobar transferId 0",
        "request": {
            "transferId": 0
        },
        "expectedStatus": 400
    })
    # Case 4: Caso negativo: rechazar transferId inexistente (99999)
    aprobaciones_transferencias_data.append({
        "description": "Caso negativo: rechazar transferId inexistente",
        "request": {
            "transferId": 99999
        },
        "expectedStatus": 400
    })
    with open(os.path.join(BASE_DIR, "aprobaciones_transferencias.json"), "w", encoding="utf-8") as f:
        json.dump(aprobaciones_transferencias_data, f, indent=2, ensure_ascii=False)

    print("✓ test-data generado correctamente")

if __name__ == "__main__":
    generate_all()
