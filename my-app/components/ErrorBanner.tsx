type ErrorBannerProps = {
  message: string;
};

/* 
 * This error banner is used for all error messages across the website;
 * it is simply a red banner that takes in a message argument
 */
export default function ErrorBanner({ message }: ErrorBannerProps) {
  if (!message) return null;

  return (
    <div
      role="alert"
      className="rounded-md border border-red-700 bg-pink-100 px-4 py-3 text-red-700"
    >
      {message}
    </div>
  );
}