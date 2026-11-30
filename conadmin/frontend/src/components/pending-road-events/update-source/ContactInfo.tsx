import { ContactInfoGetDto as Contact } from "@client-api/src"
import React from "react"
import { HiOutlineEnvelope } from "react-icons/hi2"

interface ContactInfoProps {
  contact: Contact
}

const ContactInfo: React.FC<ContactInfoProps> = ({ contact }) => {
  const {
    firstName,
    phoneAreaCode,
    email,
    phoneNumber,
    lastName,
    phoneCountryCode,
  } = contact

  const phone =
    phoneAreaCode && phoneNumber
      ? `+${phoneCountryCode} (${phoneAreaCode}) ${phoneNumber}`
      : phoneNumber || null

  return (
    <div>
      <p className="text-xs italic">Submitted By:</p>
      {email ? (
        <a
          href={`mailto:${email}`}
          target="_blank"
          rel="noopener noreferrer"
          className="group/link flex items-center space-x-1 text-blue-800 underline dark:text-blue-300">
          <span className="text-sm font-semibold">
            {firstName} {lastName}
          </span>
          <HiOutlineEnvelope className="text-sm group-hover/link:animate-bounce" />
        </a>
      ) : (
        <p className="text-sm font-semibold">
          {firstName} {lastName}
        </p>
      )}
      {phone && <p className="text-sm">{phone}</p>}
    </div>
  )
}

export default ContactInfo
