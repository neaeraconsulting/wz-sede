import React from "react"
import { UseFormRegister, FieldErrors } from "react-hook-form"
import FloatingLabelInput from "../../../shared/forms/FloatingLabelInput"
import type { ProjectPutDto as ProjectFormData } from "@client-api"

interface ContactFormFieldsProps {
  idx: number
  register: UseFormRegister<ProjectFormData>
  contactErrors: FieldErrors<ProjectFormData>["contacts"]
}

export const ContactFormFields: React.FC<ContactFormFieldsProps> = ({
  idx,
  register,
  contactErrors,
}) => {
  return (
    <div className="space-y-4">
      <div className="grid w-full grid-cols-2 gap-2 lg:grid-cols-4">
        <FloatingLabelInput
          id={`contacts.${idx}.firstName`}
          labelText="First Name"
          placeholder="Enter first name"
          {...register(`contacts.${idx}.contact.firstName`)}
          error={contactErrors?.[idx]?.contact?.firstName}
          background="page"
        />
        <FloatingLabelInput
          id={`contacts.${idx}.lastName`}
          labelText="Last Name"
          placeholder="Enter last name"
          {...register(`contacts.${idx}.contact.lastName`)}
          error={contactErrors?.[idx]?.contact?.lastName}
          background="page"
        />
        <FloatingLabelInput
          id={`contacts.${idx}.email`}
          labelText="Email"
          placeholder="Enter email address"
          type="email"
          {...register(`contacts.${idx}.contact.email`)}
          error={contactErrors?.[idx]?.contact?.email}
          background="page"
        />
        <FloatingLabelInput
          id={`contacts.${idx}.phone`}
          labelText="Phone"
          placeholder="Enter phone number"
          type="tel"
          {...register(`contacts.${idx}.contact.phone`)}
          error={contactErrors?.[idx]?.contact?.phone}
          background="page"
        />
      </div>
    </div>
  )
}
