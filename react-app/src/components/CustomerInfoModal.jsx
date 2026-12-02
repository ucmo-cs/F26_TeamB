import { Modal, Form, Button } from 'react-bootstrap';
import { useContext, useState } from 'react';
import { CustomerInfoContext } from '../contexts/CustomerInfoContext';

export function CustomerInfoModal({isEditable, switchEditMode}){
    const {customerInfo, setCustomerInfo} = useContext(CustomerInfoContext);
    const [error, setError] = useState('');

    async function handleSubmit(e) {
        e.preventDefault();
        const { phone1, phone2, phone3, ...rest } = Object.fromEntries(new FormData(e.currentTarget));
        const formData = { ...rest, phoneNumber: `${phone1}-${phone2}-${phone3}`  };
        setError('');
        try {
            const response = await fetch(`http://localhost:8081/api/customer/${customerInfo.id}`, { 
                method: 'PATCH',                                           
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ ...customerInfo, ...formData }),
            });
            if (!response.ok) throw new Error('Failed to save your changes.');
            setCustomerInfo((prev) => ({ ...prev, ...formData }));
            switchEditMode(false);
        } catch (err) {
            setError(err.message);
        }
    }

    const digits = customerInfo?.phoneNumber?.replace(/\D/g, '') ?? '';

    return (
        
        <Modal show={isEditable} onHide={() => { setError(''); switchEditMode(false); }}>
            <Modal.Header>
                <Modal.Title>Edit Customer Information</Modal.Title>
            </Modal.Header>
            <Modal.Body>
                {error && <p className="text-danger">{error}</p>}
                <Form id = "customerInfoForm" onSubmit = {handleSubmit}>
                    <Form.Group className="mb-3" controlId="formFirstName">
                        <Form.Label>First Name</Form.Label>
                        <Form.Control type="text" name="firstName" pattern="[\p{L}][\p{L} '\-]*" title="Letters only" defaultValue={customerInfo? customerInfo.firstName : ''} required />
                    </Form.Group>
                    <Form.Group className="mb-3" controlId="formLastName">
                        <Form.Label>Last Name</Form.Label>
                        <Form.Control type="text" name="lastName" pattern="[\p{L}][\p{L} '\-]*" title="Letters only" defaultValue={customerInfo? customerInfo.lastName : ''} required />
                    </Form.Group>
                    <Form.Group className="mb-3" controlId="formEmail">
                        <Form.Label>Email Address</Form.Label>
                        <Form.Control type="email" name="email" defaultValue={customerInfo? customerInfo.email : ''} required />
                    </Form.Group>
                    <Form.Group className="mb-3">
                        <Form.Label>Phone Number</Form.Label>
                        <div className="d-flex align-items-center gap-2">
                            <Form.Control type="text" name="phone1" inputMode="numeric" maxLength={3} pattern="\d{3}" title="3 digits"
                                defaultValue={digits.slice(0, 3)} style={{ width: '4.5rem' }} required />
                            -
                            <Form.Control type="text" name="phone2" inputMode="numeric" maxLength={3} pattern="\d{3}" title="3 digits"
                                defaultValue={digits.slice(3, 6)} style={{ width: '4.5rem' }} required />
                            -
                            <Form.Control type="text" name="phone3" inputMode="numeric" maxLength={4} pattern="\d{4}" title="4 digits"
                                defaultValue={digits.slice(6, 10)} style={{ width: '5.5rem' }} required />
                        </div>
                    </Form.Group>
                </Form>
            </Modal.Body>
            <Modal.Footer>
                <Button variant="secondary" onClick = {() => { setError(''); switchEditMode(false); }}>Close</Button>
                <Button variant="primary" type = "submit" form = "customerInfoForm">Save changes</Button>
            </Modal.Footer>
        </Modal>
    )
}

